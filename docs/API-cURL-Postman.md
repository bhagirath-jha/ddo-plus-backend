# API cURL / Postman Reference

Use these in Postman (Import → Raw text → paste cURL) or run in terminal.  
Replace `BASE_URL` (e.g. `http://localhost:8080`) and `YOUR_JWT_TOKEN` with your values.

---

## Employee API

**GET – List employees (optional filter by id)**  
Newest at top (ordered by `id DESC`).

```bash
curl -X GET "BASE_URL/api/employees" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**GET – Single employee by id**

```bash
curl -X GET "BASE_URL/api/employees?id=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Project Module (SubProject) API

**GET – List project modules (optional filters)**

```bash
curl -X GET "BASE_URL/api/project-modules" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**GET – By id**

```bash
curl -X GET "BASE_URL/api/project-modules?id=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**GET – By projectId**

```bash
curl -X GET "BASE_URL/api/project-modules?projectId=5" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**POST – Create project module**

```bash
curl -X POST "BASE_URL/api/project-modules" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"projectModule\":\"Module A\",\"description\":\"Description\",\"fkWttProjectId\":1,\"sort\":1}"
```

**PUT – Update project module**

```bash
curl -X PUT "BASE_URL/api/project-modules/1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"projectModule\":\"Module A Updated\",\"description\":\"Updated description\",\"fkWttProjectId\":1,\"sort\":2}"
```

**DELETE – Delete project module**

```bash
curl -X DELETE "BASE_URL/api/project-modules/1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Project Role API

**GET – List project roles (optional filter by id)**

```bash
curl -X GET "BASE_URL/api/project-roles" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

```bash
curl -X GET "BASE_URL/api/project-roles?id=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**POST – Create project role**

```bash
curl -X POST "BASE_URL/api/project-roles" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Developer\",\"description\":\"Development role\"}"
```

**PUT – Update project role**

```bash
curl -X PUT "BASE_URL/api/project-roles/1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Senior Developer\",\"description\":\"Senior dev role\",\"isActive\":\"true\"}"
```

**DELETE – Delete project role**

```bash
curl -X DELETE "BASE_URL/api/project-roles/1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Resource Allocation Request API

**GET – List resource allocation requests (optional filters: id, projectId, employeeId, requestStatus)**  
Newest at top (ordered by `id DESC`).

```bash
curl -X GET "BASE_URL/api/resource-allocation-requests" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**GET – With filters**

```bash
curl -X GET "BASE_URL/api/resource-allocation-requests?id=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

```bash
curl -X GET "BASE_URL/api/resource-allocation-requests?projectId=5&employeeId=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

```bash
curl -X GET "BASE_URL/api/resource-allocation-requests?requestStatus=Pending" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**POST – Create resource allocation request**

```bash
curl -X POST "BASE_URL/api/resource-allocation-requests" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"fkWttProjectId\":1,\"fkWttEmployeeId\":2,\"startDate\":\"2026-01-01T00:00:00Z\",\"endDate\":\"2026-12-31T23:59:59Z\",\"allocPercent\":100,\"requestStatus\":\"Pending\",\"fkWttProjectRolesId\":1,\"sendAllocationEmail\":\"Yes\"}"
```

**PUT – Update resource allocation request**

```bash
curl -X PUT "BASE_URL/api/resource-allocation-requests/1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"fkWttProjectId\":1,\"fkWttEmployeeId\":2,\"allocPercent\":50,\"requestStatus\":\"Approved\",\"requestStatusComment\":\"Approved by manager\"}"
```

**DELETE – Delete resource allocation request**

```bash
curl -X DELETE "BASE_URL/api/resource-allocation-requests/1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Postman tips

1. **Environment**: Create a variable `baseUrl` = `http://localhost:8080` and `token` = your JWT.
2. **Auth**: In the request, set **Authorization** → Type **Bearer Token** → Token: `{{token}}`.
3. **URL**: Use `{{baseUrl}}/api/employees`, `{{baseUrl}}/api/project-modules`, `{{baseUrl}}/api/project-roles`, `{{baseUrl}}/api/resource-allocation-requests` so you can switch environments easily.
