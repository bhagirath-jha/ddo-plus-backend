# Project API Testing Guide

## Prerequisites

1. **Get your JWT Token** - Login first to get the authentication token
2. **Add Required Roles** - Run the SQL script to add PROJECT_* roles to your user

---

## Step 1: Login to Get JWT Token

### cURL Command:
```bash
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "your-email@example.com",
    "password": "your-password"
  }'
```

### Postman:
- **Method**: POST
- **URL**: `http://localhost:8081/api/v1/auth/login`
- **Headers**: 
  - `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "email": "your-email@example.com",
  "password": "your-password"
}
```

**Response**: Copy the `authToken` from the response.

---

## Step 2: Add Required Roles to Your User

### Find Your User ID:
```sql
SELECT id, email FROM users WHERE email = 'your-email@example.com';
```

### Add Project Roles:
```sql
-- Replace <USER_ID> with your actual user ID from above
INSERT INTO "rolesUsers" ("userId", "roleName", "default", "createdAt", "updatedAt")
VALUES 
    (<USER_ID>, 'PROJECT_VIEW', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (<USER_ID>, 'PROJECT_ADD', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (<USER_ID>, 'PROJECT_EDIT', false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT ("userId", "roleName") DO NOTHING;
```

**Important**: After adding roles, you need to **login again** to get a new JWT token that includes the updated roles.

---

## Step 3: Test Project APIs

Replace `<YOUR_JWT_TOKEN>` with the token from Step 1.

### 1. GET /api/projects - List All Projects

**cURL:**
```bash
curl -X GET "http://localhost:8081/api/projects" \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json"
```

**With Filters:**
```bash
curl -X GET "http://localhost:8081/api/projects?id=1&isActive=true&projectStatus=Active" \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json"
```

**Postman:**
- **Method**: GET
- **URL**: `http://localhost:8081/api/projects`
- **Headers**: 
  - `Authorization: Bearer <YOUR_JWT_TOKEN>`
  - `Content-Type: application/json`
- **Query Params** (optional):
  - `id`: 1
  - `isActive`: true
  - `projectStatus`: Active
  - `customerId`: 1
  - `businessUnitId`: 1

---

### 2. GET /api/projects - Get Single Project by ID

**cURL:**
```bash
curl -X GET "http://localhost:8081/api/projects?id=1" \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json"
```

**Postman:**
- **Method**: GET
- **URL**: `http://localhost:8081/api/projects?id=1`
- **Headers**: 
  - `Authorization: Bearer <YOUR_JWT_TOKEN>`
  - `Content-Type: application/json`

---

### 3. POST /api/projects - Create New Project

**cURL:**
```bash
curl -X POST "http://localhost:8081/api/projects" \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Project",
    "purchaseOrder": "PO-12345",
    "customerId": 1,
    "businessUnitId": 1,
    "locationCity": "New York",
    "locationCountry": "USA",
    "pocName": "John Doe",
    "pocEmail": "john.doe@example.com",
    "projectType": "Development",
    "paymentTermId": 1,
    "currencyId": 1,
    "projectStatus": "Active"
  }'
```

**Postman:**
- **Method**: POST
- **URL**: `http://localhost:8081/api/projects`
- **Headers**: 
  - `Authorization: Bearer <YOUR_JWT_TOKEN>`
  - `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "name": "Test Project",
  "purchaseOrder": "PO-12345",
  "customerId": 1,
  "businessUnitId": 1,
  "locationCity": "New York",
  "locationCountry": "USA",
  "pocName": "John Doe",
  "pocEmail": "john.doe@example.com",
  "projectType": "Development",
  "paymentTermId": 1,
  "currencyId": 1,
  "projectStatus": "Active"
}
```

---

### 4. PUT /api/projects/{id} - Update Project

**cURL:**
```bash
curl -X PUT "http://localhost:8081/api/projects/1" \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Project Name",
    "locationCity": "Los Angeles",
    "projectStatus": "Inactive"
  }'
```

**Postman:**
- **Method**: PUT
- **URL**: `http://localhost:8081/api/projects/1`
- **Headers**: 
  - `Authorization: Bearer <YOUR_JWT_TOKEN>`
  - `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "name": "Updated Project Name",
  "locationCity": "Los Angeles",
  "projectStatus": "Inactive"
}
```

---

### 5. DELETE /api/projects/{id} - Soft Delete Project

**cURL:**
```bash
curl -X DELETE "http://localhost:8081/api/projects/1" \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json"
```

**Postman:**
- **Method**: DELETE
- **URL**: `http://localhost:8081/api/projects/1`
- **Headers**: 
  - `Authorization: Bearer <YOUR_JWT_TOKEN>`
  - `Content-Type: application/json`

---

## Expected Responses

### Success Responses:

**GET (200 OK):**
```json
[
  {
    "id": 1,
    "name": "Test Project",
    "purchaseOrder": "PO-12345",
    "customerId": 1,
    "businessUnitId": 1,
    "locationCity": "New York",
    "locationCountry": "USA",
    "pocName": "John Doe",
    "pocEmail": "john.doe@example.com",
    "projectType": "Development",
    "paymentTermId": 1,
    "currencyId": 1,
    "projectStatus": "Active",
    "isActive": true,
    "createdById": 1,
    "updatedById": 1,
    "createdAt": "2026-01-22T12:00:00Z",
    "updatedAt": "2026-01-22T12:00:00Z"
  }
]
```

**POST (201 CREATED):**
```json
{
  "id": 1,
  "name": "Test Project",
  ...
}
```

**PUT (200 OK):**
```json
{
  "id": 1,
  "name": "Updated Project Name",
  ...
}
```

**DELETE (200 OK):**
(Empty response body)

---

### Error Responses:

**403 Forbidden (Missing Role):**
```json
{
  "timestamp": "2026-01-22T12:31:05",
  "status": 403,
  "error": "ACCESS_DENIED",
  "message": "Access Denied",
  "path": "/api/projects",
  "details": []
}
```

**401 Unauthorized (Invalid/Missing Token):**
```json
{
  "statusCode": 401,
  "errorType": "UNAUTHORIZED",
  "message": "Missing or invalid Authorization header. Please provide a valid token.",
  "path": "/api/projects"
}
```

**400 Bad Request (Validation Error):**
```json
{
  "timestamp": "2026-01-22T12:00:00",
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Validation failed",
  "path": "/api/projects",
  "details": [
    "name: Project name is required",
    "pocEmail: POC email must be a valid email address"
  ]
}
```

**409 Conflict (Duplicate):**
```json
{
  "timestamp": "2026-01-22T12:00:00",
  "status": 409,
  "error": "DUPLICATE_PROJECT",
  "message": "Project with name 'Test Project' already exists",
  "path": "/api/projects",
  "details": []
}
```

---

## Troubleshooting

### Issue: Getting 403 Access Denied

**Solution:**
1. Check server logs for "JWT AUTH DEBUG" to see what authorities are loaded
2. Verify roles are added to database:
   ```sql
   SELECT "userId", "roleName" FROM "rolesUsers" WHERE "userId" = <YOUR_USER_ID>;
   ```
3. **Login again** after adding roles to get a new JWT token
4. Ensure role names are exactly: `PROJECT_VIEW`, `PROJECT_ADD`, `PROJECT_EDIT`

### Issue: Getting 401 Unauthorized

**Solution:**
1. Verify JWT token is included in Authorization header
2. Check token format: `Authorization: Bearer <token>` (note the space after "Bearer")
3. Token might be expired - login again to get a new token

### Issue: Getting 500 Internal Server Error

**Solution:**
1. Check server logs for detailed error messages
2. Verify database connection
3. Check that all required foreign keys exist (customerId, businessUnitId, etc.)
