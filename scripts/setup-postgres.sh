#!/usr/bin/env bash
set -euo pipefail

# Run as: wsl -d tolimanVM -- bash /mnt/c/Users/aelghoulam/Desktop/storify/scripts/setup-postgres.sh

ROLE_NAME="storify_admin"
ROLE_PASSWORD="ChkirKbarMenBoutaina"
DB_NAME="storify_master"

echo ">>> Checking PostgreSQL service..."
if ! sudo systemctl is-active --quiet postgresql; then
  sudo service postgresql start || sudo systemctl start postgresql
fi

echo ">>> Ensuring role '$ROLE_NAME' exists..."
sudo -u postgres psql -v ON_ERROR_STOP=1 <<SQL
DO \$\$
BEGIN
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname='${ROLE_NAME}') THEN
    CREATE ROLE ${ROLE_NAME} WITH LOGIN PASSWORD '${ROLE_PASSWORD}' CREATEDB;
  ELSE
    ALTER ROLE ${ROLE_NAME} WITH LOGIN PASSWORD '${ROLE_PASSWORD}' CREATEDB;
  END IF;
END
\$\$;
SQL

echo ">>> Ensuring database '$DB_NAME' exists..."
if ! sudo -u postgres psql -tAc "SELECT 1 FROM pg_database WHERE datname='${DB_NAME}'" | grep -q 1; then
  sudo -u postgres createdb -O "${ROLE_NAME}" "${DB_NAME}"
  echo "Created database ${DB_NAME}"
else
  echo "Database ${DB_NAME} already exists"
fi

echo ">>> Current roles:"
sudo -u postgres psql -c "\du ${ROLE_NAME}"

echo ">>> Database list:"
sudo -u postgres psql -c "\l ${DB_NAME}"

echo ">>> Done."
