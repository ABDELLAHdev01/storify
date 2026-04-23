#!/usr/bin/env bash
echo "--- listen_addresses ---"
sudo -u postgres psql -c "SHOW listen_addresses;"
echo "--- full pg_hba.conf ---"
sudo cat /etc/postgresql/9.6/main/pg_hba.conf
echo "--- where is 127.0.0.1 coming from in connection ---"
# Connect with a deliberately bad password to see the log entry
(PGPASSWORD=wrongpass psql -h 127.0.0.1 -U storify_admin -d postgres -c "SELECT 1;" 2>&1) || true
echo "--- recent postgres log (last 20) ---"
sudo tail -30 /var/log/postgresql/postgresql-9.6-main.log
