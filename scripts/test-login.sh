#!/usr/bin/env bash
PGPASSWORD=ChkirKbarMenBoutaina psql -h 127.0.0.1 -U storify_admin -d storify_master -c "SELECT current_user, current_database();" 2>&1
