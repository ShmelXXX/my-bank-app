#!/bin/bash
set -e

echo "=== Creating databases ==="

# Ждем, пока PostgreSQL полностью запустится
until pg_isready -U "$POSTGRES_USER"; do
  echo "Waiting for PostgreSQL to start..."
  sleep 2
done

# Создаем базы данных
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE DATABASE keycloak_db;
    GRANT ALL PRIVILEGES ON DATABASE keycloak_db TO $POSTGRES_USER;

    CREATE DATABASE transfer_db;
    GRANT ALL PRIVILEGES ON DATABASE transfer_db TO $POSTGRES_USER;

    CREATE DATABASE notification_db;
    GRANT ALL PRIVILEGES ON DATABASE notification_db TO $POSTGRES_USER;
EOSQL

echo "✅ Databases created successfully"