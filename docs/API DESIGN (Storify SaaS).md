🔹 1. API STRUCTURE RULE

👉 Always include versioning:

/api/v1/...

👉 Always tenant-aware (via subdomain + JWT)

🔹 2. AUTH APIs
🔐 Register tenant (optional admin flow)
POST /api/v1/auth/signup

Body:

{
  "businessName": "Watches Lux",
  "subdomain": "watcheslux",
  "email": "admin@watcheslux.com",
  "password": "123456"
}
🔐 Login
POST /api/v1/auth/login

Body:

{
  "email": "admin@watcheslux.com",
  "password": "123456"
}

Response:

{
  "token": "JWT_TOKEN",
  "tenant": "watcheslux"
}
🔐 Get current user
GET /api/v1/auth/me
🔹 3. PRODUCTS API 📦
➕ Create product
POST /api/v1/products
{
  "name": "Rolex Submariner",
  "price": 12000,
  "stockQuantity": 5
}
📥 Get all products
GET /api/v1/products
🔍 Get product by ID
GET /api/v1/products/{id}
✏️ Update product
PUT /api/v1/products/{id}
❌ Delete product
DELETE /api/v1/products/{id}
🔹 4. SALES API 🛒
➕ Create sale
POST /api/v1/sales
{
  "customerId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ]
}

👉 Backend will:

calculate total
decrease stock
create sale_items
📥 Get sales
GET /api/v1/sales
🔍 Get sale by ID
GET /api/v1/sales/{id}
🔹 5. CUSTOMERS API 👥
➕ Add customer
POST /api/v1/customers
{
  "name": "John Doe",
  "phone": "0612345678"
}
📥 Get customers
GET /api/v1/customers
🔹 6. INVOICES API 🧾
📄 Generate invoice (from sale)
POST /api/v1/invoices/generate/{saleId}
📥 Get invoices
GET /api/v1/invoices
🔍 Get invoice
GET /api/v1/invoices/{id}
🔹 7. DASHBOARD API 📊
📊 Get stats
GET /api/v1/dashboard/summary

Response:

{
  "totalSales": 12000,
  "numberOfSales": 45,
  "stockItems": 120
}
🔹 8. IMPORTANT DESIGN RULES
❗ 1. Never send tenant in request

Tenant comes from:

subdomain
JWT
❗ 2. Always validate stock

Before sale:

check stock
prevent negative values
❗ 3. Keep APIs simple

Don’t over-engineer:

👉 MVP rule:

CRUD + sales + invoices + dashboard
🔹 9. SERVICE LAYER FLOW

Example (Sale creation):

Controller
 → SaleService
   → check stock
   → create sale
   → create items
   → update stock
   → create invoice
🔹 10. Future APIs (NOT NOW)

Later you’ll add:

analytics
roles/permissions
notifications
exports (PDF/Excel)
payments