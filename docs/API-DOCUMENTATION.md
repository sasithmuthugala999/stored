# Stored API Documentation

Base URL: http://localhost:8080

## Authentication

### Login
POST /api/auth/login

Request:
```json
{
  "email": "admin@stored.lk",
  "password": "admin123"
}
```

Response:
```json
{
  "token": "jwt-token",
  "fullName": "Store Admin",
  "role": "ADMIN"
}
```

All protected endpoints require:
Authorization: Bearer {token}

### Register Staff
POST /api/auth/register

Request:
```json
{
  "fullName": "Staff User",
  "email": "staff2@stored.lk",
  "password": "staff123"
}
```

## Products
GET /api/products
GET /api/products/{id}
POST /api/products
PUT /api/products/{id}
DELETE /api/products/{id}

Product request body:
```json
{
  "name": "Premium Wireless Mouse",
  "category": "Electronics",
  "price": 3990.00,
  "stock": 12,
  "reorderLevel": 5,
  "supplierId": 1,
  "sku": "EL-MOUSE-PRO"
}
```

## Suppliers
GET /api/suppliers
GET /api/suppliers/{id}
POST /api/suppliers
PUT /api/suppliers/{id}
DELETE /api/suppliers/{id}

Supplier request body:
```json
{
  "name": "Ceylon Premium Supplies",
  "contactPerson": "Nimal Perera",
  "email": "orders@ceylonsupplies.lk",
  "phone": "0771234567",
  "address": "Colombo",
  "status": "ACTIVE"
}
```

## Orders
GET /api/orders
GET /api/orders/{id}
POST /api/orders
PATCH /api/orders/{id}/status
DELETE /api/orders/{id}

Order request body:
```json
{
  "customerName": "Walk-in Customer",
  "customerPhone": "0770000000",
  "status": "PROCESSING",
  "items": [
    { "productId": 1, "quantity": 2 }
  ]
}
```

Status update body:
```json
{ "status": "COMPLETED" }
```

## Analytics
GET /api/analytics

Returns products, suppliers, orders, low stock count, inventory value and sales value.
