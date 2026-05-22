# myblogplus API Notes

This document records the backend API status by version. Keep implementation aligned with `AGENTS.md`: do not jump ahead to later version features.

## Base

- Local backend: `http://localhost:8080`
- API prefix: `/api`
- Admin API prefix: `/api/admin`
- Response shape:

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## Authentication

Authenticated requests must include:

```http
Authorization: Bearer <token>
```

Current backend security rules:

- `GET /api/health`: public
- `GET /api/health/redis`: public
- `POST /api/auth/login`: public
- `GET /api/articles/**`: public
- `GET /api/categories/**`: public
- `GET /api/tags/**`: public
- `/api/admin/**`: admin role required
- Other endpoints: login required

## Implemented APIs

### Health

```http
GET /api/health
```

### Redis Health

```http
GET /api/health/redis
```

### Login

```http
POST /api/auth/login
Content-Type: application/json
```

Request:

```json
{
  "username": "admin",
  "password": "your-password"
}
```

Response:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "jwt-token",
    "username": "admin",
    "nickname": "Administrator",
    "role": "admin"
  }
}
```

Failure cases:

| Case | code | message |
|---|---:|---|
| Username or password is wrong | 401 | username or password is incorrect |
| User is disabled | 403 | user is disabled |
| Missing username or password | 400 | request parameter is invalid |

### Login Check

```http
GET /api/auth/check
Authorization: Bearer <token>
```

Response:

```json
{
  "code": 200,
  "message": "success",
  "data": "ok"
}
```

Without a valid token, this endpoint returns `401`.

### Current User

```http
GET /api/auth/me
Authorization: Bearer <token>
```

Response:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "role": "admin"
  }
}
```

### Admin Permission Check

```http
GET /api/admin/auth/check
Authorization: Bearer <admin-token>
```

Response:

```json
{
  "code": 200,
  "message": "success",
  "data": "ok"
}
```

Failure cases:

| Case | code | message |
|---|---:|---|
| Missing or invalid token | 401 | unauthorized |
| Valid token without admin role | 403 | forbidden |

### Public Article List

```http
GET /api/articles?pageNum=1&pageSize=10&keyword=Spring&categoryId=1&tagId=2
```

Only `published` articles are returned.

### Public Article Detail

```http
GET /api/articles/{id}
```

Only `published` articles are visible. Draft and hidden articles return not found.

## V0.2 Notes

- JWT is stateless. Logout is handled on the frontend by removing the local token.
- `BLOG_JWT_SECRET` must be configured in production and should be at least 32 characters.
- The backend, not the frontend, enforces admin access for `/api/admin/**`.

## Next Versions

- V0.3: admin article management
- V0.4: category and tag management
- V0.5: comment management
- V0.6: search and reading experience improvements
