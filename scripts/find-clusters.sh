#!/usr/bin/env bash
echo "--- pg_lsclusters ---"
pg_lsclusters 2>&1 || true
echo "--- listening sockets ---"
sudo ss -tlnp 2>/dev/null | grep -E 'postgres|5432'
echo "--- all pg_hba.conf files ---"
sudo find / -name pg_hba.conf 2>/dev/null
echo "--- find postgres processes ---"
ps -ef | grep -E '[p]ostgres' | head -20
