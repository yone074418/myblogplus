# myblogplus

个人博客系统，按版本逐步开发。当前仓库重点是 Spring Boot 后端，前端将在后续版本按 `AGENTS.md` 的版本顺序补齐。

## 当前进度

### V0.1 前台基础展示后端能力

- 后端基础工程
- 统一返回结构 `Result`
- 分页返回结构 `PageResult`
- MyBatis Plus 配置
- MySQL 数据模型与建表脚本
- 文章公开列表接口
- 文章公开详情接口
- 只公开 `published` 状态文章

### V0.2 登录和权限后端能力

- 管理员登录接口
- BCrypt 密码校验
- JWT 生成与解析
- JWT 请求过滤器
- 当前登录用户接口
- 登录状态校验接口
- 管理员权限校验接口
- `/api/admin/**` 后端接口级权限拦截
- 401 / 403 统一 JSON 返回

## 技术栈

- Java 17
- Spring Boot 3.3.5
- Spring Security
- JWT
- MyBatis Plus 3.5.7
- MySQL
- Redis，可选
- Maven

## 项目结构

```text
myblog/
├── blog-backend/              # Spring Boot backend
├── API_DOCUMENT.md            # API notes
├── AGENTS.md                  # development rules
├── PRD.md                     # product requirements
├── TECH_DESIGN.md             # technical design
└── DARABASE.md                # database notes
```

## 本地启动

进入后端目录：

```powershell
cd D:\Study\codexProject\myblog\blog-backend
```

如本地数据库配置不同，可先设置环境变量：

```powershell
$env:BLOG_DB_URL="jdbc:mysql://localhost:3306/vibecoding-myblog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
$env:BLOG_DB_USERNAME="root"
$env:BLOG_DB_PASSWORD="1234"
$env:BLOG_JWT_SECRET="please-change-this-secret-to-at-least-32-chars"
```

启动：

```powershell
mvn spring-boot:run
```

运行测试：

```powershell
mvn test
```

数据库脚本：

```text
blog-backend/src/main/resources/db/schema.sql
```

## 已实现接口

### 健康检查

```http
GET /api/health
GET /api/health/redis
```

### 登录和权限

```http
POST /api/auth/login
GET /api/auth/check
GET /api/auth/me
GET /api/admin/auth/check
```

鉴权请求头：

```http
Authorization: Bearer <token>
```

### 文章公开查询

```http
GET /api/articles?pageNum=1&pageSize=10
GET /api/articles/{id}
```

更多接口说明见 [API_DOCUMENT.md](API_DOCUMENT.md)。

## 版本规划

- V0.1：前台基础展示版本
- V0.2：登录和权限版本
- V0.3：后台文章管理版本
- V0.4：分类和标签管理版本
- V0.5：评论管理版本
- V0.6：搜索和阅读体验优化版本
- V1.0：完整可展示版本

## 开发备注

- 严格按版本推进，不提前实现后续复杂功能。
- 前台只能展示 `published` 文章。
- 后台管理接口必须由后端校验登录状态和管理员角色。
- JWT 密钥不能使用默认值部署到线上。
