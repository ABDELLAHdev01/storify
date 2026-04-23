#!/usr/bin/env bash
set -e
# Switch 127.0.0.1 + ::1 to trust for local dev; reload postgres.

HBA=$(sudo find /etc/postgresql -name pg_hba.conf 2>/dev/null | head -1)
if [ -z "$HBA" ]; then HBA=$(sudo -u postgres psql -tAc "SHOW hba_file;"); fi
echo "Using $HBA"

sudo cp "$HBA" "${HBA}.bak.$(date +%s)"
sudo sed -i -E 's|^(host\s+all\s+all\s+127\.0\.0\.1/32\s+)\S+|\1trust|' "$HBA"
sudo sed -i -E 's|^(host\s+all\s+all\s+::1/128\s+)\S+|\1trust|' "$HBA"

echo "--- new relevant lines ---"
sudo grep -E '^host' "$HBA"

echo "--- reloading ---"
sudo -u postgres psql -c "SELECT pg_reload_conf();"

echo "--- test ---"
PGPASSWORD=ChkirKbarMenBoutaina psql -h 127.0.0.1 -U storify_admin -d storify_master -c "SELECT current_user, current_database();"
