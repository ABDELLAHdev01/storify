#!/usr/bin/env bash
set -euo pipefail
# Run as root: wsl -d tolimanVM -u root -- bash /mnt/c/Users/aelghoulam/Desktop/storify/scripts/reset-password.sh

service postgresql start >/dev/null 2>&1 || systemctl start postgresql >/dev/null 2>&1 || true

su - postgres -c "psql -v ON_ERROR_STOP=1 <<'SQL'
DO \$\$
BEGIN
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname='storify_admin') THEN
    CREATE ROLE storify_admin WITH LOGIN PASSWORD 'ChkirKbarMenBoutaina' CREATEDB;
  ELSE
    ALTER ROLE storify_admin WITH LOGIN PASSWORD 'ChkirKbarMenBoutaina' CREATEDB;
  END IF;
END
\$\$;
SQL"

if ! su - postgres -c "psql -tAc \"SELECT 1 FROM pg_database WHERE datname='storify_master'\"" | grep -q 1; then
  su - postgres -c "createdb -O storify_admin storify_master"
fi

echo ">>> Testing password login..."
PGPASSWORD=ChkirKbarMenBoutaina psql -h 127.0.0.1 -U storify_admin -d storify_master -c "SELECT current_user, current_database();"
echo ">>> OK"
