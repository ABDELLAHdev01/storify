🔹 1. Tenant Identification Strategy
✅ Approach: Subdomain-based tenancy

Each tenant is identified by subdomain:

dupless.storify.ma → tenant = dupless
watcheslux.storify.ma → tenant = watcheslux
🔹 2. DNS Configuration

You must configure:

Wildcard DNS:
*.storify.ma → your server IP

👉 This allows unlimited tenants without manual DNS config.

🔹 3. Request Flow (VERY IMPORTANT)

Every request follows this:

User accesses:

https://dupless.storify.ma

Backend extracts subdomain:

dupless

System checks main database:

tenants table → find "dupless"
Retrieve:
database name
tenant config
Switch datasource dynamically
Execute request in the correct database
🔹 4. Database Strategy
✅ Database-per-tenant
🗄️ A. Main Database (shared)

Purpose: manage tenants

Tables:

tenants
- id
- name
- subdomain
- db_name
- created_at

users (optional global auth)
- id
- email
- password
- tenant_id
🗄️ B. Tenant Database (per client)

Each tenant DB contains:

products
customers
sales
sale_items
invoices
stock_movements

👉 IMPORTANT:
All tenant DBs must have the SAME schema

🔹 5. Backend Architecture (Spring Boot)
Core components:
1. Tenant Resolver

Extracts subdomain from request

2. Tenant Context

Stores current tenant (ThreadLocal)

3. Multi-Tenant DataSource

Switch DB dynamically

👉 Use:

Hibernate Multi-Tenancy
Strategy: DATABASE
🔹 6. Tenant Resolution Example (logic)

Pseudo-flow:

request → dupless.storify.ma

extract "dupless"

tenant = find in main DB

set TenantContext(dupless)

route to database: db_dupless
🔹 7. Authentication Strategy
✅ Recommended (simple)
User belongs to ONE tenant
Login tied to subdomain

👉 Example:
User logs in at:

dupless.storify.ma/login

System ensures:

user belongs to "dupless"
cannot access other tenants
🔹 8. Tenant Provisioning (Creation Flow)

When a new client registers:

Create tenant in main DB

Generate database name

db_<tenant>
Create database
Run migrations (tables)
Assign subdomain
Create admin user
🔹 9. Security Rules 🔐
No cross-tenant queries
Strict DB isolation
Validate tenant on every request
Never trust frontend for tenant info
🔹 10. Deployment Basics

You’ll need:

Backend (Spring Boot)
PostgreSQL
Nginx (for routing subdomains)
⚠️ Critical Advice

Don’t try to build:

auto DB creation
full DevOps
scaling system

👉 at the beginning

Start with:

manually create 2–3 tenant DBs
hardcode mapping if needed
validate concept
🧠 You’re now here

You officially have:

✅ PRD
✅ Multi-tenant architecture