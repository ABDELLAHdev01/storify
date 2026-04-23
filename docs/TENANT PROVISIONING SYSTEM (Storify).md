This is what happens when a new client signs up and gets their own:

watcheslux.storify.ma

🔹 1. What provisioning must do

When a new tenant is created, your system must:

Create tenant in main DB
Create a new database
Run schema (tables)
Create admin user
Return subdomain ready to use
🔹 2. Provisioning Flow (IMPORTANT)
SIGNUP REQUEST
   ↓
Create tenant (main DB)
   ↓
Generate DB name (db_watcheslux)
   ↓
Create PostgreSQL database
   ↓
Run Flyway/Liquibase migrations
   ↓
Create admin user
   ↓
Return: watcheslux.storify.ma
🔹 3. Tenant Service (Core Logic)

This is your main backend brain:

@Service
public class TenantProvisioningService {

    public void createTenant(String name, String subdomain) {

        // 1. Save tenant in main DB
        Tenant tenant = new Tenant();
        tenant.setName(name);
        tenant.setSubdomain(subdomain);
        tenant.setDbName("db_" + subdomain);

        tenantRepository.save(tenant);

        // 2. Create database
        createDatabase(tenant.getDbName());

        // 3. Initialize schema
        runMigrations(tenant.getDbName());

        // 4. Create default admin
        createAdminUser(tenant);
    }
}
🔹 4. Create Database (PostgreSQL)

You execute raw SQL:

private void createDatabase(String dbName) {
    jdbcTemplate.execute("CREATE DATABASE " + dbName);
}

👉 Simple but effective for MVP

🔹 5. Run Migrations (Flyway recommended)

You MUST use Flyway or Liquibase.

👉 Example idea:

Flyway.configure()
    .dataSource(url + dbName, user, pass)
    .load()
    .migrate();
🔹 6. Admin User Creation

After DB is ready:

private void createAdminUser(Tenant tenant) {

    User admin = new User();
    admin.setEmail("admin@" + tenant.getSubdomain());
    admin.setPassword(passwordEncoder.encode("123456"));
    admin.setTenantId(tenant.getId());

    userRepository.save(admin);
}
🔹 7. Signup API (Frontend entry point)
@PostMapping("/signup")
public ResponseEntity<?> signup(@RequestBody SignupRequest req) {

    tenantProvisioningService.createTenant(
        req.getBusinessName(),
        req.getSubdomain()
    );

    return ResponseEntity.ok("Tenant created");
}
🔹 8. IMPORTANT DESIGN DECISION
❗ DO NOT fully automate at first

Start like this:

Phase 1 (MVP)
manually approve tenant creation
DB created manually or semi-auto
Phase 2
full automation (what we designed above)
🔹 9. Security Rules 🔐

Provisioning must ensure:

No duplicate subdomains
DB name always unique
Admin password forced reset on first login
🔹 10. Folder addition in your backend

Add:

provisioning/
   TenantProvisioningService
   DatabaseProvisioner
   MigrationRunner