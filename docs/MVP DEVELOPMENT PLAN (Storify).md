🎯 Goal of MVP
Build a working SaaS where a real seller can:


log in


add products


record a sale


reduce stock


see basic dashboard


👉 Nothing more. No fancy stuff yet.

🔹 PHASE 0 — PROJECT SETUP (Day 1)
🧱 Backend foundation


Spring Boot project setup


PostgreSQL setup


Flyway (or Liquibase)


Base packages structure


🔐 Add:


Spring Security (basic JWT ready)


TenantContext + filter



🔹 PHASE 1 — MULTI-TENANT CORE (MOST IMPORTANT)
👉 If this is wrong, everything breaks later.
Build in this order:
1. Tenant model (main DB)


tenants table


users table (linked to tenant)



2. Tenant resolution


subdomain extraction


TenantContext



3. Dynamic database switching


MultiTenantConnectionProvider


Hibernate config



4. Manual test
👉 Before continuing:


create 2 tenants manually


verify DB switching works



🔹 PHASE 2 — AUTH SYSTEM 🔐
Build:
1. Signup (simple version)


create tenant


create DB manually or semi-auto


create admin user



2. Login


validate user + tenant


return JWT



3. JWT filter


extract user


extract tenant


validate subdomain match



👉 At end of phase:
✔ user can login per subdomain
✔ system is fully isolated

🔹 PHASE 3 — PRODUCTS MODULE 📦
Build:
1. Product entity


name


price


stockQuantity



2. CRUD APIs


create product


list products


update product


delete product



3. Stock logic


manual stock update


no sales yet



👉 Goal:
✔ user can manage inventory

🔹 PHASE 4 — SALES MODULE 🛒
This is where your SaaS becomes useful.
Build:
1. Create sale API


select customer


add products


quantity



2. Business logic
When sale happens:


reduce stock


calculate total


create sale_items



3. Store sales


sales table


sale_items table



👉 Goal:
✔ real transaction system working

🔹 PHASE 5 — CUSTOMERS 👥
Build:


add customer


list customers


attach to sales



👉 Keep it simple:
No CRM features yet

🔹 PHASE 6 — DASHBOARD 📊
Build simple stats:


total sales


number of orders


total stock items


👉 NO analytics yet
Just basic SQL aggregation

🔹 PHASE 7 — INVOICES 🧾 (OPTIONAL MVP+)
Only if time:


generate invoice from sale


store invoice number


basic PDF later



🧠 DEVELOPMENT ORDER (VERY IMPORTANT)
Follow exactly:
1. Multi-tenancy core2. Auth system3. Products4. Sales5. Customers6. Dashboard7. Invoices (optional)

⚠️ RULES TO NOT FAIL
❌ Don’t do:


frontend before backend works


invoices before sales


analytics early


automation early


microservices (BIG NO)



✅ Do:


test each module alone


keep DB simple


validate tenant isolation constantly


