#!/usr/bin/env bash
echo "--- systemctl status postgresql ---"
sudo systemctl status postgresql --no-pager 2>&1 | head -20 || true
echo "--- ss -tlnp 5432 (needs root) ---"
sudo ss -tlnp 2>/dev/null | grep -E "5432|postgres" || ss -tln 2>/dev/null | grep 5432 || true
echo "--- pg_lsclusters ---"
pg_lsclusters 2>&1 || true
echo "--- Postgres version (via socket) ---"
sudo -u postgres psql -c "SELECT version();" 2>&1 | head -5 || true
echo "--- Does ALTER ROLE persist? ---"
sudo -u postgres psql -c "SELECT rolname, rolcanlogin FROM pg_roles WHERE rolname='storify_admin';" 2>&1 || true
