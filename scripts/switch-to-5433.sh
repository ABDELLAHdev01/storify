#!/usr/bin/env bash
set -e
CONF=/etc/postgresql/9.6/main/postgresql.conf
HBA=/etc/postgresql/9.6/main/pg_hba.conf

echo "--- backup + switch to port 5433, listen_addresses=* ---"
cp "$CONF" "${CONF}.bak.$(date +%s)"
sed -i -E "s|^#?\s*port\s*=.*|port = 5433|" "$CONF"
sed -i -E "s|^#?\s*listen_addresses\s*=.*|listen_addresses = '*'|" "$CONF"

echo "--- widen pg_hba.conf ---"
if ! grep -qE '^host\s+all\s+all\s+0\.0\.0\.0/0\s+trust' "$HBA"; then
  echo "host all all 0.0.0.0/0 trust" >> "$HBA"
fi

echo "--- restart ---"
pg_ctlcluster 9.6 main restart
sleep 2

echo "--- cluster status ---"
pg_lsclusters

echo "--- test from WSL on new port ---"
PGPASSWORD=ChkirKbarMenBoutaina psql -h 127.0.0.1 -p 5433 -U storify_admin -d storify_master -c "SELECT current_user, current_database(), inet_server_port();"
