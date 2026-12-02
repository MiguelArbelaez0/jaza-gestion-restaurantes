#!/bin/sh
set -eu

# Spring recibe las credenciales por separado mediante DB_USERNAME y DB_PASSWORD.
if [ -n "${RENDER_POSTGRES_URL:-}" ]; then
    export DATABASE_URL="jdbc:postgresql://${RENDER_POSTGRES_URL##*@}"
    unset RENDER_POSTGRES_URL
fi
exec java -jar /app/app.jar
