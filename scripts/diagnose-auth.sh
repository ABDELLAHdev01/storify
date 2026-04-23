#!/usr/bin/env bash
echo "--- pg_hba.conf (relevant lines) ---"
sudo grep -E '^[^#]' /etc/postgresql/*/main/pg_hba.conf 2>/dev/null || sudo find / -name pg_hba.conf 2>/dev/null | head -3 | xargs -I {} sh -c 'echo "=== {} ==="; sudo grep -E "^[^#]" "{}"'
echo "--- password_encryption setting ---"
sudo -u postgres psql -c "SHOW password_encryption;" 2>&1
echo "--- storify_admin hash ---"
sudo -u postgres psql -c "SELECT rolname, substr(rolpassword, 1, 20) AS hash_prefix FROM pg_authid WHERE rolname='storify_admin';" 2>&1
echo "--- try password via unix socket ---"
PGPASSWORD=ChkirKbarMenBoutaina psql -h /var/run/postgresql -U storify_admin -d postgres -c "SELECT 'socket_ok';" 2>&1
