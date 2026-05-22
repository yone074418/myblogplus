# myblogplus 个人博客系统

个人博客系统，采用前后端分离方式逐步开发。当前仓库已完成后端基础工程、文章公开查询接口，以及 V0.2 登录和权限版本的后端接口与鉴权能力。

开发必须遵守 `AGENTS.md` 的版本顺序：先完成核心闭环，再进入下一版本；不要提前实现点赞、收藏、订阅、复杂后台等扩展能力。

## 当前进度

### V0.1 前台基础展示后端能力

已完成：

- Spring Boot 后端基础工程
- 统一返回结构 `Result`
- 分页返回结构 `PageResult`
- MyBatis Plus 配置
- MySQL 数据模型与建表脚本
- 文章公开列表接口
- 文章公开详情接口
- 分类公开列表接口
- 标签公开列表接口
- 前台只展示 `published` 状态文章
- 草稿和下架文章不会通过公开详情接口访问

未完成：

- Vue 3 前端工程
- 前台首页
- 文章列表页
- 文章详情页
- 分类展示与筛选页前端
- 标签展示与筛选页前端
- 前端移动端基础适配

### V0.2 登录和权限版本

已完成后端：

- 管理员登录接口
- BCrypt 密码校验
- JWT 生成与解析
- JWT 请求过滤器
- 当前登录用户接口
- 登录状态校验接口
- 管理员权限校验接口
- `/api/admin/**` 后端接口级权限拦截
- 401 / 403 统一 JSON 返回
- 登录和鉴权自动化测试

未完成前端：

- 登录页
- JWT 登录联调
- 登录状态保存
- 退出登录
- 路由权限拦截
- 后台入口页占位
- 登录页卡通小人 / 吉祥物微交互
- Token 失效后的重新登录处理

## 技术栈

- Java 17
- Spring Boot 3.3.5
- Spring Security
- JWT
- MyBatis Plus 3.5.7
- MySQL
- Redis，可选
- Maven

规划中的前端技术栈：

- Vue 3
- Vite
- TypeScript
- Vue Router
- Pinia
- Element Plus
- Tailwind CSS
- Axios

## 项目结构

```text
myblog/
├── blog-backend/              # Spring Boot 后端
├── API_DOCUMENT.md            # 接口说明和版本接口规划
├── AGENTS.md                  # 开发规则
├── PRD.md                     # 产品需求
├── TECH_DESIGN.md             # 技术设计
└── DARABASE.md                # 数据库设计说明
```

## 本地启动后端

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

### V0.3 后台文章查看接口

```http
GET /api/admin/articles?pageNum=1&pageSize=10&keyword=Spring&status=draft&categoryId=1
GET /api/admin/articles/{id}
POST /api/admin/articles
PUT /api/admin/articles/{id}
POST /api/admin/articles/{id}/publish
GET /api/admin/articles/{id}/preview
DELETE /api/admin/articles/{id}
```

说明：

- 已实现管理员文章分页列表和管理员文章详情。
- 需要 `Authorization: Bearer <admin-token>`。
- 接口由 `/api/admin/**` 权限规则保护，只允许管理员访问。
- 管理员可以查看 `draft`、`published`、`hidden` 等所有状态文章。
- `POST /api/admin/articles` 已实现新增草稿文章，创建后固定保存为 `draft`，不发布文章。
- 新增草稿允许标题和 Markdown 正文为空，可选绑定分类和多个标签。
- V0.3 后台文章管理后端闭环已完成：支持编辑保存草稿、预览、发布和删除文章。
- 编辑保存草稿会替换或清空文章标签关联，发布时校验标题和 Markdown 正文不能为空。
- 删除文章会同步删除 `article_tag` 关联。
- 本小步不包含隐藏文章、分类管理、标签管理、评论管理或前端页面。

### 分类和标签公开查询

```http
GET /api/categories
GET /api/tags
```

更多接口说明见 [API_DOCUMENT.md](API_DOCUMENT.md)。

## 未实现功能清单

### V0.1 前台基础展示版本

- 创建 Vue 3 + Vite + TypeScript 前端工程
- 创建 `BlogLayout`
- 实现首页
- 实现文章列表
- 实现文章详情
- 实现分类展示
- 实现标签展示
- 接入文章、分类、标签公开接口
- Mock 或接口兼容空状态
- 移动端基础适配

### V0.2 登录和权限版本

- 创建登录页
- 登录表单接入 `POST /api/auth/login`
- Pinia 保存登录状态和用户信息
- Axios 请求拦截器自动携带 JWT
- 响应拦截器处理 401 / 403
- 路由守卫拦截后台页面
- 退出登录并清理 Token
- 接入 `GET /api/auth/me`
- 接入 `GET /api/auth/check`
- 接入 `GET /api/admin/auth/check`
- 登录页小人微交互
- 后台首页占位，不实现复杂管理能力

### V0.3 后台文章管理版本

- 后端闭环已完成：管理员文章列表、详情、新增草稿、编辑保存草稿、预览、发布、删除。
- 前端后台页面、Markdown 编辑器、离开编辑页未保存提示仍未实现。
- 分类管理、标签管理、评论管理仍按 V0.4 / V0.5 后续版本处理。

- 后台首页
- 后台文章管理列表
- 新建文章
- 编辑文章
- 保存草稿
- 文章预览
- 发布文章
- 删除文章
- Markdown 编辑器
- 离开编辑页前未保存提示
- 发布文章时标题和正文不能为空

### V0.4 分类和标签管理版本

- 分类管理列表
- 新增分类
- 编辑分类
- 删除分类
- 分类名称重复校验
- 标签管理列表
- 新增标签
- 编辑标签
- 删除标签
- 标签名称重复校验
- 文章绑定分类
- 文章绑定多个标签
- 前台分类筛选
- 前台标签筛选

### V0.5 评论管理版本

- 文章详情页评论展示
- 前台只展示允许展示的评论
- 后台评论列表
- 评论审核
- 评论隐藏
- 评论删除
- 评论内容安全过滤，防止恶意脚本

### V0.6 搜索和阅读体验优化版本

- 文章搜索
- 文章目录
- 代码高亮
- 返回顶部
- 阅读量统计
- 上一篇 / 下一篇
- 空状态优化
- 加载状态优化
- 代码块移动端不撑破页面

### V1.0 完整可展示版本

- 前台展示完整
- 后台管理完整
- 权限控制完整
- 文章发布流程完整
- 移动端适配完成
- 项目可以部署和演示

## 开发备注

- 严格按版本推进，不提前实现后续复杂功能。
- 前台只能展示 `published` 文章。
- 草稿和下架文章只能管理员在后台查看。
- 后台管理接口必须由后端校验登录状态和管理员角色。
- JWT 密钥不能使用默认值部署到线上。
- 删除类操作前端必须二次确认，后端必须做权限校验。
