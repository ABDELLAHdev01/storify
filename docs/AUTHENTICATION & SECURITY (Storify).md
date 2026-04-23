🔹 1. Core Idea (VERY IMPORTANT)

In a multi-tenant SaaS:

👉 Authentication ≠ Authorization ≠ Tenant selection

You must separate all 3:

Auth → who are you? (login)
Tenant resolution → which business are you in?
Authorization → what can you do?
🔹 2. Login Strategy
✅ Recommended approach for your case:

👉 Login is tenant-aware

User logs in from:

watcheslux.storify.ma/login

System automatically knows:

tenant = watcheslux
🔹 3. Authentication Flow
User → login page (subdomain)
     → backend extracts tenant
     → validate user in that tenant DB
     → generate JWT token
     → return token
🔹 4. JWT Structure (IMPORTANT)

Your JWT MUST include tenant info:

{
  "userId": 12,
  "email": "test@store.com",
  "tenant": "watcheslux",
  "role": "ADMIN"
}

👉 Why?
So every request knows the tenant without guessing.

🔹 5. Security Context Setup

When request comes:

JWT → decoded → extract tenant → set TenantContext

So flow becomes:

Request
 → JWT Filter
 → extract user + tenant
 → set SecurityContext
 → set TenantContext
 → continue request
🔹 6. Spring Security Architecture
🔐 Add filters:
1. JWT Filter
Validates token
Extracts user + tenant
2. Tenant Filter
Ensures subdomain matches JWT tenant
🔹 7. Security Filter Chain
http
  .csrf().disable()
  .sessionManagement()
  .sessionCreationPolicy(STATELESS)
  .and()
  .authorizeHttpRequests()
  .requestMatchers("/auth/**").permitAll()
  .anyRequest().authenticated();
🔹 8. User Model (IMPORTANT UPDATE)

Your user must include role + tenant:

@Entity
public class User {

    @Id
    private Long id;

    private String email;
    private String password;

    private Long tenantId;

    private String role; // ADMIN, STAFF
}
🔹 9. Login Service Flow
public LoginResponse login(String email, String password, String tenant) {

    User user = userRepository.findByEmailAndTenant(email, tenant);

    if (!passwordEncoder.matches(password, user.getPassword())) {
        throw new RuntimeException("Invalid credentials");
    }

    String token = jwtService.generateToken(user, tenant);

    return new LoginResponse(token);
}
🔹 10. Tenant Isolation Security Rule (CRITICAL)

👉 NEVER trust frontend tenant

You MUST enforce:

Rule:
JWT tenant == subdomain tenant

If mismatch:

reject request immediately
🔹 11. Authorization (Roles)

Start simple:

ADMIN → full access
USER → limited access

Example:

@PreAuthorize("hasRole('ADMIN')")
🔹 12. Security Threats You Must Prevent

❌ Cross-tenant data access
❌ Token reuse across tenants
❌ Hardcoded tenant IDs
❌ Missing tenant validation

🔹 13. Request Security Flow (FULL)
1. Request → watcheslux.storify.ma
2. JWT filter validates token
3. Extract user + tenant
4. Compare with subdomain
5. Set SecurityContext
6. Set TenantContext
7. Continue to controller
8. Hibernate uses correct DB