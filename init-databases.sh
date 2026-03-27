set -e

# Создаем базу для Keycloak
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
    CREATE DATABASE keycloak_db;
EOSQL

echo "Database keycloak_db created"