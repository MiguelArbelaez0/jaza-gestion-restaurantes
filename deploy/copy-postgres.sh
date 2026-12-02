#!/bin/sh
# Ejecutar únicamente después de que la versión de solo lectura haya drenado las escrituras del servicio anterior.
set -eu
umask 077
here=$(dirname "$0")
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
export PGCONNECT_TIMEOUT=20 PGOPTIONS='-c timezone=UTC -c statement_timeout=120000'
source_url="postgresql://${RENDER_POSTGRES_URL##*@}"
target_url=${JAZA_EXTERNAL_JDBC_URL#jdbc:}
source_pg() { tool=$1; shift; PGUSER="$DB_USERNAME" PGPASSWORD="$DB_PASSWORD" "$tool" --dbname="$source_url" "$@"; }
target_psql() { PGUSER="$JAZA_EXTERNAL_DB_USERNAME" PGPASSWORD="$JAZA_EXTERNAL_DB_PASSWORD" psql -XqAt -v ON_ERROR_STOP=1 --dbname="$target_url" "$@"; }
fail() { echo "JAZA: $1" >&2; exit 1; }

if [ "$(target_psql -c "SELECT to_regclass('jaza_migration.verified_import') IS NOT NULL")" = t ]; then
  echo 'JAZA: la importación verificada ya está registrada.'
  exit 0
fi
empty=$(target_psql -c "SELECT NOT EXISTS (SELECT 1 FROM pg_class WHERE relnamespace='public'::regnamespace AND relkind IN ('r','p','v','m','S','f'))")
[ "$empty" = t ] || fail 'El destino contiene objetos. No se modificó.'
tables=$(source_pg psql -XqAt -v ON_ERROR_STOP=1 -c "SELECT string_agg(tablename, ',' ORDER BY tablename) FROM pg_tables WHERE schemaname='public'")
[ "$tables" = 'advisories,flyway_schema_history,internal_notes,proposals,quote_requests' ] || fail 'El esquema de origen no coincide con JAZA.'

snapshot() {
  source_pg psql -XqAt -F '|' -v ON_ERROR_STOP=1 -f "$here/migration-manifest.sql" \
    -c 'SELECT * FROM pg_temp.jaza_manifest() ORDER BY table_name'
}
snapshot > "$work/before"
source_pg pg_dump --format=custom --no-owner --no-acl --schema=public --file="$work/source.dump"
snapshot > "$work/after"
cmp -s "$work/before" "$work/after" || fail 'El origen cambió durante la copia. Reintentar en modo de solo lectura.'

pg_restore --list "$work/source.dump" > "$work/list"
# El esquema public ya existe en la base administrada de destino.
awk '!/ SCHEMA - public / && !/ COMMENT - SCHEMA public /' "$work/list" > "$work/objects"
pg_restore --no-owner --no-acl --use-list="$work/objects" --file="$work/restore.sql" "$work/source.dump"
cat > "$work/check.sql" <<SQL
CREATE TEMP TABLE expected(table_name text, row_count bigint, checksum text);
\copy expected FROM '$work/before' WITH (FORMAT text, DELIMITER '|')
DO \$\$ BEGIN
  IF EXISTS (SELECT 1 FROM expected FULL JOIN pg_temp.jaza_manifest() actual USING (table_name)
      WHERE expected.row_count IS DISTINCT FROM actual.row_count OR expected.checksum IS DISTINCT FROM actual.checksum) THEN
    RAISE EXCEPTION 'El contenido del destino no coincide con el origen';
  END IF;
END \$\$;
CREATE SCHEMA jaza_migration;
CREATE TABLE jaza_migration.verified_import AS SELECT *, now() AS verified_at FROM expected;
SQL
# La restauración, la comparación y el comprobante se confirman en una sola transacción.
target_psql --single-transaction -f "$work/restore.sql" -f "$here/migration-manifest.sql" -f "$work/check.sql" \
  > "$work/restore.out" 2> "$work/restore.err" || {
    sed -n '/ERROR:/ {s/.*ERROR:/ERROR:/;p;}' "$work/restore.err" | head -1 >&2
    fail 'Restauración revertida. El origen sigue intacto.'
  }
cut -d '|' -f1,2 "$work/before"
echo 'JAZA: copia PostgreSQL verificada, fila por fila.'
