# Master Modules CRUD API - cURL Commands for Postman

## 🔑 Authentication & Login

All endpoints require JWT authentication. First, login to get your JWT token, then use it in the `Authorization` header for all subsequent requests.

### POST /api/v1/auth/login
**Login and get JWT token**

```bash
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "your-password"
  }'
```

**Example Request:**
```bash
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@walkingtree.com",
    "password": "password123"
  }'
```

**Example Response:**
```json
{
  "id": 1,
  "email": "user@walkingtree.com",
  "nickname": "John Doe",
  "phone": "+1234567890",
  "appLang": "en",
  "message": "Login successful",
  "authToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxIiwiaWF0IjoxNjE2MjM5MDIyfQ...",
  "roles": [
    {
      "id": 1,
      "name": "admin"
    },
    {
      "id": 2,
      "name": "PROJECT_VIEW"
    }
  ],
  "createdAt": "2026-01-23T10:00:00+05:30",
  "updatedAt": "2026-01-23T10:00:00+05:30"
}
```

**Important:** Copy the `authToken` value from the response and use it in the `Authorization: Bearer YOUR_JWT_TOKEN` header for all other API calls.

**Error Responses:**

**400 BAD REQUEST - Missing credentials:**
```json
{
  "timestamp": "2026-01-23T12:00:00",
  "status": 400,
  "error": "INVALID_CREDENTIALS",
  "message": "Email is required"
}
```

**404 NOT FOUND - User not found:**
```json
{
  "timestamp": "2026-01-23T12:00:00",
  "status": 404,
  "error": "USER_NOT_FOUND",
  "message": "No account found with this email address"
}
```

**401 UNAUTHORIZED - Wrong password:**
```json
{
  "timestamp": "2026-01-23T12:00:00",
  "status": 401,
  "error": "INVALID_CREDENTIALS",
  "message": "Incorrect password"
}
```

---

## 📝 Using the JWT Token

After login, use the `authToken` in all subsequent requests:

```bash
curl -X GET "http://localhost:8081/api/customers" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json"
```

**Replace `YOUR_JWT_TOKEN` in all examples below with your actual token from login response.**

---

## 📦 1. CUSTOMER CRUD APIs

### GET /api/customers
**Get all active customers**

```bash
curl -X GET "http://localhost:8081/api/customers" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

**Get single customer by ID**
```bash
curl -X GET "http://localhost:8081/api/customers?id=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

---

### POST /api/customers
**Create new customer**

```bash
curl -X POST http://localhost:8081/api/customers \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Acme Corporation",
    "description": "Leading technology solutions provider",
    "pocFromSales": "John Doe"
  }'
```

**Minimal request (only name required):**
```bash
curl -X POST http://localhost:8081/api/customers \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Tech Solutions Inc"
  }'
```

---

### PUT /api/customers/{id}
**Update customer**

```bash
curl -X PUT http://localhost:8081/api/customers/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Acme Corporation Updated",
    "description": "Updated description",
    "pocFromSales": "Jane Smith",
    "isActive": true
  }'
```

**Partial update (only update name):**
```bash
curl -X PUT http://localhost:8081/api/customers/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "New Customer Name"
  }'
```

---

### DELETE /api/customers/{id}
**Soft delete customer (sets isActive=false)**

```bash
curl -X DELETE http://localhost:8081/api/customers/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

**Note:** Will return 409 CONFLICT if customer is referenced by any project.

---

## 🏢 2. BUSINESS UNIT CRUD APIs

### GET /api/business-units
**Get all active business units**

```bash
curl -X GET "http://localhost:8081/api/business-units" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

**Get single business unit by ID**
```bash
curl -X GET "http://localhost:8081/api/business-units?id=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

---

### POST /api/business-units
**Create new business unit**

```bash
curl -X POST http://localhost:8081/api/business-units \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Engineering Division",
    "buOwner": "Sarah Johnson",
    "employeeId": 100,
    "buSponsorEmployeeId": 101
  }'
```

**Minimal request (only name required):**
```bash
curl -X POST http://localhost:8081/api/business-units \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Sales Division"
  }'
```

---

### PUT /api/business-units/{id}
**Update business unit**

```bash
curl -X PUT http://localhost:8081/api/business-units/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Engineering Division Updated",
    "buOwner": "Michael Brown",
    "employeeId": 200,
    "buSponsorEmployeeId": 201,
    "isActive": true
  }'
```

**Partial update:**
```bash
curl -X PUT http://localhost:8081/api/business-units/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "buOwner": "New Owner Name"
  }'
```

---

### DELETE /api/business-units/{id}
**Soft delete business unit**

```bash
curl -X DELETE http://localhost:8081/api/business-units/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

**Note:** Will return 409 CONFLICT if business unit is referenced by any project.

---

## 💰 3. CURRENCY CRUD APIs

### GET /api/currencies
**Get all active currencies**

```bash
curl -X GET "http://localhost:8081/api/currencies" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

**Get single currency by ID**
```bash
curl -X GET "http://localhost:8081/api/currencies?id=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

---

### POST /api/currencies
**Create new currency**

```bash
curl -X POST http://localhost:8081/api/currencies \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "US Dollar",
    "symbol": "USD",
    "inrEquivalent": 83.25
  }'
```

**Another example:**
```bash
curl -X POST http://localhost:8081/api/currencies \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Euro",
    "symbol": "EUR",
    "inrEquivalent": 90.50
  }'
```

**Note:** `inrEquivalent` must be greater than 0.

---

### PUT /api/currencies/{id}
**Update currency**

```bash
curl -X PUT http://localhost:8081/api/currencies/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "US Dollar Updated",
    "symbol": "USD",
    "inrEquivalent": 84.00,
    "isActive": true
  }'
```

**Update only exchange rate:**
```bash
curl -X PUT http://localhost:8081/api/currencies/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "inrEquivalent": 85.75
  }'
```

---

### DELETE /api/currencies/{id}
**Soft delete currency**

```bash
curl -X DELETE http://localhost:8081/api/currencies/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

**Note:** Will return 409 CONFLICT if currency is referenced by any project.

---

## 📄 4. PAYMENT TERM CRUD APIs

### GET /api/payment-terms
**Get all payment terms**

```bash
curl -X GET "http://localhost:8081/api/payment-terms" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

**Get single payment term by ID**
```bash
curl -X GET "http://localhost:8081/api/payment-terms?id=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

---

### POST /api/payment-terms
**Create new payment term**

```bash
curl -X POST http://localhost:8081/api/payment-terms \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Net 30",
    "description": "Payment due within 30 days"
  }'
```

**Another example:**
```bash
curl -X POST http://localhost:8081/api/payment-terms \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Net 60",
    "description": "Payment due within 60 days"
  }'
```

**Minimal request (only name required):**
```bash
curl -X POST http://localhost:8081/api/payment-terms \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Cash on Delivery"
  }'
```

---

### PUT /api/payment-terms/{id}
**Update payment term**

```bash
curl -X PUT http://localhost:8081/api/payment-terms/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Net 30 Updated",
    "description": "Updated payment terms description"
  }'
```

**Partial update:**
```bash
curl -X PUT http://localhost:8081/api/payment-terms/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "New description only"
  }'
```

---

### DELETE /api/payment-terms/{id}
**Hard delete payment term**

```bash
curl -X DELETE http://localhost:8081/api/payment-terms/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json"
```

**Note:** Will return 409 CONFLICT if payment term is referenced by any project. This is a **hard delete** (no isActive field).

---

## 🔄 Complete Testing Flow Example

### Step 1: Login to get JWT token
```bash
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": { ... }
}
```

### Step 2: Create Master Data (in order)
```bash
# 1. Create Customer
curl -X POST http://localhost:8081/api/customers \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "Test Customer"}'

# 2. Create Business Unit
curl -X POST http://localhost:8081/api/business-units \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "Test BU"}'

# 3. Create Currency
curl -X POST http://localhost:8081/api/currencies \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "USD", "symbol": "$", "inrEquivalent": 83.25}'

# 4. Create Payment Term
curl -X POST http://localhost:8081/api/payment-terms \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "Net 30"}'
```

### Step 3: Create Project using master data IDs
```bash
curl -X POST http://localhost:8081/api/projects \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Project",
    "customerId": 1,
    "businessUnitId": 1,
    "currencyId": 1,
    "paymentTermId": 1,
    "locationCity": "Mumbai",
    "locationCountry": "India",
    "pocName": "John Doe",
    "pocEmail": "john@example.com",
    "projectType": "Development"
  }'
```

---

## ⚠️ Common Error Responses

### 400 BAD REQUEST - Validation Error
```json
{
  "timestamp": "2026-01-23T12:00:00",
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Validation failed",
  "details": [
    "Customer name is required",
    "INR Equivalent must be greater than 0"
  ]
}
```

### 401 UNAUTHORIZED - Missing/Invalid Token
```json
{
  "statusCode": 401,
  "errorType": "UNAUTHORIZED",
  "message": "Invalid or expired token."
}
```

### 403 FORBIDDEN - Insufficient Permissions
```json
{
  "timestamp": "2026-01-23T12:00:00",
  "status": 403,
  "error": "ACCESS_DENIED",
  "message": "Access Denied Current user authorities: [member]"
}
```

### 404 NOT FOUND - Entity Not Found
```json
{
  "timestamp": "2026-01-23T12:00:00",
  "status": 404,
  "error": "CUSTOMER_NOT_FOUND",
  "message": "Customer with ID 999 not found"
}
```

### 409 CONFLICT - Duplicate or In Use
```json
{
  "timestamp": "2026-01-23T12:00:00",
  "status": 409,
  "error": "DUPLICATE_CUSTOMER",
  "message": "Customer with name 'Acme Corporation' already exists"
}
```

```json
{
  "timestamp": "2026-01-23T12:00:00",
  "status": 409,
  "error": "CUSTOMER_IN_USE",
  "message": "Cannot delete customer. It is referenced by one or more projects."
}
```

---

## 📝 Postman Collection Import

You can also import these as a Postman collection. Create a new collection and add requests with:

**Base URL:** `http://localhost:8081`

**Headers (for all requests):**
- `Authorization`: `Bearer {{jwt_token}}`
- `Content-Type`: `application/json`

**Environment Variables:**
- `base_url`: `http://localhost:8081`
- `jwt_token`: (set after login)

---

## 🎯 Quick Reference Table

| Module | GET | POST | PUT | DELETE |
|--------|-----|------|-----|--------|
| **Customer** | `/api/customers` | `/api/customers` | `/api/customers/{id}` | `/api/customers/{id}` |
| **Business Unit** | `/api/business-units` | `/api/business-units` | `/api/business-units/{id}` | `/api/business-units/{id}` |
| **Currency** | `/api/currencies` | `/api/currencies` | `/api/currencies/{id}` | `/api/currencies/{id}` |
| **Payment Term** | `/api/payment-terms` | `/api/payment-terms` | `/api/payment-terms/{id}` | `/api/payment-terms/{id}` |

**Required Permissions:**
- `MASTER_VIEW` - for GET endpoints
- `MASTER_ADD` - for POST endpoints
- `MASTER_EDIT` - for PUT and DELETE endpoints
- `admin` or `root` roles have full access

---

## ✅ Testing Checklist

- [ ] Login and get JWT token
- [ ] Create Customer (POST)
- [ ] Get all Customers (GET)
- [ ] Get single Customer (GET with id param)
- [ ] Update Customer (PUT)
- [ ] Create Business Unit (POST)
- [ ] Get all Business Units (GET)
- [ ] Update Business Unit (PUT)
- [ ] Create Currency (POST)
- [ ] Get all Currencies (GET)
- [ ] Update Currency (PUT)
- [ ] Create Payment Term (POST)
- [ ] Get all Payment Terms (GET)
- [ ] Update Payment Term (PUT)
- [ ] Create Project using master data IDs
- [ ] Try to delete Customer referenced by Project (should fail with 409)
- [ ] Delete Payment Term not referenced (should succeed)

---

**Happy Testing! 🚀**
