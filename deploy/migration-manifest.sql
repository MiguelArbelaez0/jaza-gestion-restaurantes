-- Compara las filas completas, incluidos UUID, fechas, notas, tokens y versiones de Flyway.
CREATE FUNCTION pg_temp.jaza_manifest()
RETURNS TABLE(table_name text, row_count bigint, checksum text)
LANGUAGE plpgsql AS $$
DECLARE name text;
BEGIN
  FOR name IN SELECT tablename FROM pg_tables WHERE schemaname='public' ORDER BY tablename LOOP
    RETURN QUERY EXECUTE format(
      'SELECT %L::text, count(*), encode(sha256(convert_to(coalesce(string_agg(h, '''' ORDER BY h COLLATE "C"), ''''), ''UTF8'')), ''hex'')
         FROM (SELECT encode(sha256(convert_to(to_jsonb(r)::text, ''UTF8'')), ''hex'') AS h FROM public.%I r) hashed',
      name, name);
  END LOOP;
END $$;
