#!/bin/sh
set -eu

if [ -n "${JAZA_EXTERNAL_JDBC_URL:-}" ] || [ -n "${RENDER:-}" ]; then
    export DATABASE_URL="${JAZA_EXTERNAL_JDBC_URL:?Configura la URL JDBC de PostgreSQL}"
    export DB_USERNAME="${JAZA_EXTERNAL_DB_USERNAME:?Configura el usuario de PostgreSQL}"
    export DB_PASSWORD="${JAZA_EXTERNAL_DB_PASSWORD:?Configura la contraseña de PostgreSQL}"
    # Permite a Neon suspender el cómputo cuando el portal no tiene actividad.
    export SPRING_DATASOURCE_HIKARI_MINIMUMIDLE=0
    export SPRING_DATASOURCE_HIKARI_IDLETIMEOUT=60000
    export SPRING_DATASOURCE_HIKARI_KEEPALIVETIME=0
fi
exec java -jar /app/app.jar
