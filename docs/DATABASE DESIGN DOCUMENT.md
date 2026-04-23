We’ll split it into 2 levels:

Main database (shared)
Tenant database (per client)
🔹 1. MAIN DATABASE (Shared)

This DB manages tenants and global access.

📌 Table: tenants
tenants (
  id              BIGSERIAL PRIMARY KEY,
  name            VARCHAR(100),
  subdomain       VARCHAR(100) UNIQUE,
  db_name         VARCHAR(100) UNIQUE,
  created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
📌 Table: users

(keep it simple for now)

users (
  id              BIGSERIAL PRIMARY KEY,
  email           VARCHAR(150) UNIQUE,
  password        VARCHAR(255),
  tenant_id       BIGINT,
  created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

👉 This means:

Each user belongs to ONE tenant
Login is scoped per business
🔹 2. TENANT DATABASE (Per Client)

Each tenant has the SAME schema.

📦 Table: products
products (
  id              BIGSERIAL PRIMARY KEY,
  name            VARCHAR(150),
  description     TEXT,
  price           DECIMAL(10,2),
  stock_quantity  INT,
  created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
👥 Table: customers
customers (
  id              BIGSERIAL PRIMARY KEY,
  name            VARCHAR(150),
  phone           VARCHAR(50),
  address         TEXT,
  created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
🛒 Table: sales
sales (
  id              BIGSERIAL PRIMARY KEY,
  customer_id     BIGINT,
  total_amount    DECIMAL(10,2),
  created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  FOREIGN KEY (customer_id) REFERENCES customers(id)
);
🧾 Table: sale_items
sale_items (
  id              BIGSERIAL PRIMARY KEY,
  sale_id         BIGINT,
  product_id      BIGINT,
  quantity        INT,
  price           DECIMAL(10,2),

  FOREIGN KEY (sale_id) REFERENCES sales(id),
  FOREIGN KEY (product_id) REFERENCES products(id)
);
🧾 Table: invoices
invoices (
  id              BIGSERIAL PRIMARY KEY,
  sale_id         BIGINT UNIQUE,
  invoice_number  VARCHAR(50),
  created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  FOREIGN KEY (sale_id) REFERENCES sales(id)
);
📊 Table: stock_movements (IMPORTANT 🔥)

This avoids future problems.

stock_movements (
  id              BIGSERIAL PRIMARY KEY,
  product_id      BIGINT,
  change_quantity INT,
  type            VARCHAR(50), -- SALE / MANUAL / RESTOCK
  created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  FOREIGN KEY (product_id) REFERENCES products(id)
);

👉 Why this matters:

You can track stock history
Debug issues later
Add analytics easily
🔗 Relationships Overview
1 Customer → many Sales
1 Sale → many Sale Items
1 Product → many Sale Items
1 Sale → 1 Invoice
⚠️ Important Design Decisions
❗ 1. Don’t rely only on stock_quantity

Always:

update stock
AND log in stock_movements
❗ 2. Price stored in sale_items

Even if product price changes later:

old sales stay correct
❗ 3. Invoice linked to sale (1-1)

Simple and clean for MVP

