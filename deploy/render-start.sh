#!/bin/sh
set -eu

case "${JAZA_MIGRATION_PHASE:-legacy}" in
    hold) set -- -Djaza.migration.read-only=true ;;
    import|external)
        if [ "$JAZA_MIGRATION_PHASE" = import ]; then /bin/sh /app/copy-postgres.sh; fi
        export DATABASE_URL="${JAZA_EXTERNAL_JDBC_URL:?}" DB_USERNAME="${JAZA_EXTERNAL_DB_USERNAME:?}" DB_PASSWORD="${JAZA_EXTERNAL_DB_PASSWORD:?}"
        unset RENDER_POSTGRES_URL
        set --
        ;;
    legacy) set -- ;;
    *) echo 'Fase de migración desconocida' >&2; exit 1 ;;
esac
if [ -n "${RENDER_POSTGRES_URL:-}" ]; then
    export DATABASE_URL="jdbc:postgresql://${RENDER_POSTGRES_URL##*@}"
    unset RENDER_POSTGRES_URL
fi
exec java "$@" -jar /app/app.jar
