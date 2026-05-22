# Blog Backend

Spring Boot backend for the personal blog project.

## Current Version

V0.2 login and permission backend is now available:

- `POST /api/auth/login`
- `GET /api/auth/check`
- `GET /api/auth/me`
- `GET /api/admin/auth/check`
- JWT authentication filter
- Admin permission guard for `/api/admin/**`

## Run

Enter the backend directory first:

```powershell
cd D:\Study\codexProject\myblog\blog-backend
```

Set database environment variables if your local MySQL settings differ:

```powershell
$env:BLOG_DB_URL="jdbc:mysql://localhost:3306/vibecoding-myblog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
$env:BLOG_DB_USERNAME="root"
$env:BLOG_DB_PASSWORD="1234"
$env:BLOG_REDIS_HOST="127.0.0.1"
$env:BLOG_REDIS_PORT="6379"
$env:BLOG_REDIS_DATABASE="0"
$env:BLOG_REDIS_PASSWORD=""
$env:BLOG_JWT_SECRET="please-change-this-secret-to-at-least-32-chars"
```

Start the backend:

```powershell
mvn spring-boot:run
```

The database schema is in `src/main/resources/db/schema.sql`.

## Test

```powershell
mvn test
```

## API Smoke Test

Login:

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "your-password"
}
```

Check login token:

```http
GET http://localhost:8080/api/auth/check
Authorization: Bearer <token>
```

Get current user:

```http
GET http://localhost:8080/api/auth/me
Authorization: Bearer <token>
```

Check admin permission:

```http
GET http://localhost:8080/api/admin/auth/check
Authorization: Bearer <admin-token>
```

Redis connectivity can be checked after startup:

```powershell
Invoke-RestMethod http://127.0.0.1:8080/api/health/redis
```
