# myblogplus API Notes

This document records implemented backend APIs and planned APIs by version. Keep implementation aligned with `AGENTS.md`: do not jump ahead to later version features.

## Base

- Local backend: `http://localhost:8080`
- API prefix: `/api`
- Admin API prefix: `/api/admin`
- Auth header:

```http
Authorization: Bearer <token>
```

Unified response:

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

Paged response:

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [],
    "total": 0,
    "pageNum": 1,
    "pageSize": 10
  }
}
```

## Security Rules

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

Query parameters:

| Parameter | Type | Required | Default | Description |
|---|---|---|---|---|
| pageNum | number | no | 1 | Page number |
| pageSize | number | no | 10 | Page size, capped by backend |
| keyword | string | no | none | Match title and summary |
| categoryId | number | no | none | Filter by category |
| tagId | number | no | none | Filter by tag |

### Public Article Detail

```http
GET /api/articles/{id}
```

Only `published` articles are visible. Draft and hidden articles return not found.

### Admin Article List

```http
GET /api/admin/articles?pageNum=1&pageSize=10&keyword=Spring&status=draft&categoryId=1
Authorization: Bearer <admin-token>
```

Admin endpoint. Requires login and admin role through the `/api/admin/**` security rule.

Admin can see articles in any status, including `draft`, `published`, and `hidden`.

Query parameters:

| Parameter | Type | Required | Default | Description |
|---|---|---|---|---|
| pageNum | number | no | 1 | Page number |
| pageSize | number | no | 10 | Page size, capped by backend |
| keyword | string | no | none | Match title and summary |
| status | string | no | none | Filter by article status |
| categoryId | number | no | none | Filter by category |

Sort:

- `isTop` descending
- `updatedAt` descending
- `id` descending

Response data is `PageResult<ArticleVO>`. `ArticleVO` includes category name and tags.

### Admin Article Detail

```http
GET /api/admin/articles/{id}
Authorization: Bearer <admin-token>
```

Admin endpoint. Requires login and admin role through the `/api/admin/**` security rule.

Admin can view any article status. Response data is `ArticleDetailVO`, including `contentMd`, `categoryName`, and `tags`.

Failure cases:

| Case | code | message |
|---|---:|---|
| Article does not exist | 404 | article not found |

### Admin Create Draft Article

```http
POST /api/admin/articles
Authorization: Bearer <admin-token>
Content-Type: application/json
```

Admin endpoint. Requires login and admin role through the `/api/admin/**` security rule.

This endpoint only creates a new article and saves it as `draft`. It does not publish, hide, or delete articles.

Request:

```json
{
  "title": "Draft title",
  "summary": "Draft summary",
  "contentMd": "# Markdown content",
  "coverImage": "/cover.png",
  "categoryId": 1,
  "tagIds": [1, 2],
  "isTop": false
}
```

Rules:

- `status` is always saved as `draft`.
- `authorId` comes from the current logged-in admin.
- `title`, `contentMd`, `categoryId`, and `tagIds` may be empty for drafts.
- `viewCount`, `likeCount`, and `commentCount` start from `0`.
- `publishedAt` is `null`.
- When `tagIds` is empty or omitted, no `article_tag` relation is written.

Response data is `ArticleDetailVO`, including the new article `id`, `status = draft`, `contentMd`, `categoryName`, and `tags`.

### Admin Update Draft Article

```http
PUT /api/admin/articles/{id}
Authorization: Bearer <admin-token>
Content-Type: application/json
```

Admin endpoint. Requires login and admin role through the `/api/admin/**` security rule.

This endpoint edits an existing article and saves it as `draft`. It does not publish the article.

Rules:

- Missing article returns `404` with `article not found`.
- `title` and `contentMd` may be empty.
- `status` is always saved as `draft`.
- `authorId`, `viewCount`, `likeCount`, `commentCount`, and `createdAt` are not changed.
- `updatedAt` is set to the current time.
- `publishedAt` is cleared.
- `title`, `summary`, `contentMd`, `coverImage`, `categoryId`, and `isTop` are updated from the request.
- When `tagIds` is empty or omitted, existing `article_tag` relations are cleared.
- When `tagIds` has values, existing `article_tag` relations are replaced.

Response data is `ArticleDetailVO`.

### Admin Publish Article

```http
POST /api/admin/articles/{id}/publish
Authorization: Bearer <admin-token>
```

Admin endpoint. Requires login and admin role through the `/api/admin/**` security rule.

Rules:

- Missing article returns `404` with `article not found`.
- Empty `title` returns `400` with `title is required`.
- Empty `contentMd` returns `400` with `content is required`.
- `status` is set to `published`.
- `publishedAt` and `updatedAt` are set to the current time.
- Tag relations are not changed.

Response data is `ArticleDetailVO`.

### Admin Preview Article

```http
GET /api/admin/articles/{id}/preview
Authorization: Bearer <admin-token>
```

Admin endpoint. Requires login and admin role through the `/api/admin/**` security rule.

Admin can preview an article in any status. This endpoint returns `ArticleDetailVO` and does not modify article status or any article fields.

Failure cases:

| Case | code | message |
|---|---:|---|
| Article does not exist | 404 | article not found |

### Admin Delete Article

```http
DELETE /api/admin/articles/{id}
Authorization: Bearer <admin-token>
```

Admin endpoint. Requires login and admin role through the `/api/admin/**` security rule.

Rules:

- Missing article returns `404` with `article not found`.
- The article is deleted.
- Related `article_tag` rows are deleted together.
- Frontend double confirmation is handled by the frontend later.

Response data is `null`.

### Public Category List

```http
GET /api/categories
```

Public endpoint. No login is required. Only enabled categories with `status = 1` are returned.

Sort:

- `sortOrder` ascending
- `id` descending

Response:

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "Backend",
      "description": "Java and Spring notes",
      "articleCount": 12
    }
  ]
}
```

### Public Tag List

```http
GET /api/tags
```

Public endpoint. No login is required.

Sort:

- `articleCount` descending
- `id` descending

Response:

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "Spring Boot",
      "color": "#409eff",
      "articleCount": 8
    }
  ]
}
```

## Planned APIs

### V0.1 Public Display

Backend implemented:

```http
GET /api/categories
GET /api/tags
```

Purpose:

- Show enabled categories on the blog frontend.
- Show tags for filtering and navigation.
- Support article filtering by `categoryId` and `tagId` together with `GET /api/articles`.

### V0.2 Frontend Auth Integration

Backend implemented, frontend not implemented:

```http
POST /api/auth/login
GET /api/auth/check
GET /api/auth/me
GET /api/admin/auth/check
```

Frontend still needs:

- Login page
- Token storage
- Axios auth header
- Route guards
- Logout
- Login mascot interaction
- Token expired handling

### V0.3 Admin Article Management

Implemented in backend steps:

```http
GET /api/admin/articles?pageNum=1&pageSize=10&keyword=Spring&status=draft&categoryId=1
GET /api/admin/articles/{id}
POST /api/admin/articles
PUT /api/admin/articles/{id}
POST /api/admin/articles/{id}/publish
GET /api/admin/articles/{id}/preview
DELETE /api/admin/articles/{id}
```

Not implemented:

```http
POST /api/admin/articles/draft
POST /api/admin/articles/{id}/hide
```

Rules:

- All endpoints require admin role.
- Admin can see draft, published, and hidden articles.
- Frontend public pages still show only `published` articles.
- Publishing requires non-empty title and content.
- Delete must be confirmed by frontend and authorized by backend.
- Backend V0.3 admin article management loop is complete.
- Category management, tag management, comment management, hidden article workflow, and frontend pages are not part of this step.

### V0.4 Category And Tag Management

Not implemented:

```http
GET /api/admin/categories?pageNum=1&pageSize=10&keyword=backend
POST /api/admin/categories
PUT /api/admin/categories/{id}
DELETE /api/admin/categories/{id}
GET /api/admin/tags?pageNum=1&pageSize=10&keyword=Spring
POST /api/admin/tags
PUT /api/admin/tags/{id}
DELETE /api/admin/tags/{id}
```

Rules:

- All admin endpoints require admin role.
- Category names cannot duplicate.
- Tag names cannot duplicate.
- Deleting a category with articles should be blocked.
- Deleting a tag should remove `article_tag` relations, not delete articles.

### V0.5 Comment Management

Not implemented:

```http
GET /api/articles/{articleId}/comments?pageNum=1&pageSize=10
POST /api/comments
GET /api/admin/comments?pageNum=1&pageSize=10&articleId=1&status=pending
POST /api/admin/comments/{id}/approve
POST /api/admin/comments/{id}/hide
POST /api/admin/comments/{id}/reject
DELETE /api/admin/comments/{id}
```

Rules:

- Public article detail shows only approved comments.
- Admin can review, hide, reject, and delete comments.
- Comment content must be filtered against unsafe scripts.
- Visitor comment submission can remain optional for MVP.

### V0.6 Search And Reading Experience

Not implemented:

```http
POST /api/articles/{id}/view
GET /api/articles/{id}/neighbors
```

Frontend not implemented:

- Search page
- Article table of contents
- Code highlighting
- Back to top
- Empty and loading states
- Mobile reading refinements

## V0.2 Notes

- JWT is stateless. Logout is handled on the frontend by removing the local token.
- `BLOG_JWT_SECRET` must be configured in production and should be at least 32 characters.
- The backend, not the frontend, enforces admin access for `/api/admin/**`.
