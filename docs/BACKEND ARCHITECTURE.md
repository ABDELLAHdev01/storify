We’ll design this so you can:

support multi-tenancy cleanly
scale later
not regret your structure in 2 weeks
🔹 1. Global Architecture Style

👉 Use:
Layered Architecture (simple + effective)

Controller → Service → Repository → Database
🔹 2. Project Structure (IMPORTANT)

Here’s how your Spring Boot project should look:

com.storify

├── config
│   ├── multitenancy
│   ├── security
│
├── controller
│
├── service
│
├── repository
│
├── entity
│
├── dto
│
├── mapper
│
├── exception
│
└── util
🔹 3. Multi-Tenancy Core Components

This is the core of your SaaS 👇

🧠 A. TenantContext (ThreadLocal)

Stores current tenant per request

public class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    public static void setTenant(String tenant) {
        CURRENT_TENANT.set(tenant);
    }

    public static String getTenant() {
        return CURRENT_TENANT.get();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
🌐 B. Tenant Filter (VERY IMPORTANT)

Intercept every request and extract subdomain

@Component
public class TenantFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        HttpServletRequest req = (HttpServletRequest) request;

        String host = req.getServerName(); // dupless.storify.ma
        String tenant = host.split("\\.")[0];

        TenantContext.setTenant(tenant);

        try {
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
🗄️ C. MultiTenantConnectionProvider

This is what switches DB dynamically.

👉 You’ll implement:

getConnection(tenantId)
🔄 D. CurrentTenantIdentifierResolver

Tells Hibernate which tenant is active

public class CurrentTenantIdentifierResolverImpl
        implements CurrentTenantIdentifierResolver {

    @Override
    public String resolveCurrentTenantIdentifier() {
        return TenantContext.getTenant();
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
⚙️ E. Hibernate Config
spring.jpa.properties.hibernate.multiTenancy=DATABASE
spring.jpa.properties.hibernate.multi_tenant_connection_provider=yourProvider
spring.jpa.properties.hibernate.tenant_identifier_resolver=yourResolver
🔹 4. Feature Structure Example

Let’s take Product 👇

📦 Entity
@Entity
public class Product {
    @Id @GeneratedValue
    private Long id;

    private String name;
    private BigDecimal price;
    private Integer stockQuantity;
}
📥 Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
🧠 Service
@Service
public class ProductService {

    public Product create(Product product) {
        return productRepository.save(product);
    }
}
🌐 Controller
@RestController
@RequestMapping("/products")
public class ProductController {

    @PostMapping
    public Product create(@RequestBody Product product) {
        return productService.create(product);
    }
}
🔹 5. DTO + Mapper (DON’T SKIP)

👉 Never expose entities directly

Example:

public class ProductDTO {
    public String name;
    public BigDecimal price;
}
🔹 6. Exception Handling

Global handler:

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handle(Exception ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
🔹 7. Security (Simple for now)

Start with:

Basic login
JWT later

👉 Don’t overcomplicate at start

🔹 8. Request Flow (FULL)

Here’s what happens when user calls API:

Request → TenantFilter
        → extract subdomain
        → set TenantContext
        → Hibernate resolves tenant
        → correct DB used
        → Controller → Service → Repo
        → Response
⚠️ Critical Mistakes to Avoid

❌ Don’t hardcode tenant everywhere
❌ Don’t skip TenantContext cleanup
❌ Don’t mix tenant data in same DB
❌ Don’t expose entities directly