# myblogplus 个人博客系统

这是一个前后端分离个人博客项目，目前仓库中已完成后端基础工程和文章前台公开查询接口。项目目标是逐步实现文章展示、登录权限、后台内容管理、分类标签管理、评论管理和阅读体验优化。

## 技术栈

- 后端：Spring Boot 3.3.5
- ORM：MyBatis Plus 3.5.7
- 权限认证：Spring Security + JWT
- 数据库：MySQL
- 缓存：Redis，可选
- 构建工具：Maven
- Java：17

> 前端规划为 Vue 3 + Vite + TypeScript + Vue Router + Pinia + Element Plus + Tailwind CSS，但当前仓库尚未创建前端项目。

## 项目结构

```text
myblog/
├── blog-backend/              # Spring Boot 后端
│   ├── src/main/java/com/example/blog
│   │   ├── common             # 统一返回、分页、错误码
│   │   ├── config             # 跨域、MyBatis Plus、Security 配置
│   │   ├── controller         # 接口控制器
│   │   ├── dto                # 请求参数对象
│   │   ├── entity             # 数据库实体
│   │   ├── exception          # 全局异常处理
│   │   ├── mapper             # MyBatis Plus Mapper
│   │   ├── security           # JWT 和登录用户模型
│   │   ├── service            # 业务接口
│   │   └── vo                 # 返回对象
│   └── src/main/resources/db/schema.sql
├── AGENTS.md                  # 开发约束
├── PRD.md                     # 产品需求
├── TECH_DESIGN.md             # 技术设计
└── DARABASE.md                # 数据库设计说明
```

## 已完成内容

按实现先后顺序：

1. 后端基础工程搭建
   - Spring Boot 项目结构
   - Maven 依赖配置
   - MyBatis Plus 配置
   - 统一返回结构 `Result`
   - 分页返回结构 `PageResult`
   - 全局错误码 `ErrorCode`
   - 全局异常处理

2. 数据模型和数据库脚本
   - 用户表 `user`
   - 文章表 `article`
   - 分类表 `category`
   - 标签表 `tag`
   - 文章标签关联表 `article_tag`
   - 评论表 `comment`
   - 建表脚本：`blog-backend/src/main/resources/db/schema.sql`

3. 基础配置
   - MySQL 数据源配置
   - Redis 连接配置
   - CORS 配置
   - Spring Security 基础配置
   - JWT 工具类和登录用户模型

4. 健康检查接口
   - `GET /api/health`
   - `GET /api/health/redis`

5. 登录接口骨架
   - `POST /api/auth/login`
   - 已有 DTO、VO、Service、JWT 相关代码

6. 文章前台公开查询接口
   - `GET /api/articles`
   - `GET /api/articles/{id}`
   - 列表分页查询
   - 只查询 `published` 状态文章
   - 支持关键词查询标题和摘要
   - 支持分类筛选 `categoryId`
   - 支持标签筛选 `tagId`
   - 返回分类名称和标签列表
   - 草稿和下架文章不能通过公开详情接口访问

7. 自动化测试
   - `Result` 单元测试
   - Redis 配置测试
   - Spring Boot 上下文测试
   - 文章公开查询 Service 测试

## 当前可用接口

### 健康检查

```http
GET http://localhost:8080/api/health
```

### Redis 健康检查

```http
GET http://localhost:8080/api/health/redis
```

### 文章公开列表

```http
GET http://localhost:8080/api/articles?pageNum=1&pageSize=10
```

可选参数：

- `pageNum`：页码，默认 1
- `pageSize`：每页数量，默认 10，最大 50
- `keyword`：关键词，匹配标题和摘要
- `categoryId`：分类 ID
- `tagId`：标签 ID

### 文章公开详情

```http
GET http://localhost:8080/api/articles/1
```

只有 `published` 状态文章可以被公开查询。

## 本地运行

进入后端目录：

```powershell
cd D:\Study\codexProject\myblog\blog-backend
```

默认数据库配置：

```yaml
url: jdbc:mysql://localhost:3306/vibecoding-myblog
username: root
password: 1234
```

如果本地配置不同，可以通过环境变量覆盖：

```powershell
$env:BLOG_DB_URL="jdbc:mysql://localhost:3306/vibecoding-myblog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
$env:BLOG_DB_USERNAME="root"
$env:BLOG_DB_PASSWORD="1234"
```

启动后端：

```powershell
mvn spring-boot:run
```

运行测试：

```powershell
mvn test
```

## 测试数据示例

```sql
CREATE DATABASE IF NOT EXISTS `vibecoding-myblog`
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

INSERT INTO `user`
(id, username, password, nickname, role, status)
VALUES
(1, 'admin', '$2a$10$dummy', '管理员', 'admin', 1);

INSERT INTO category
(id, name, description, sort_order, article_count, status)
VALUES
(1, '后端', 'Spring Boot 和服务端开发', 1, 1, 1);

INSERT INTO tag
(id, name, color, article_count)
VALUES
(1, 'Spring Boot', '#67C23A', 1),
(2, 'MyBatis Plus', '#409EFF', 1);

INSERT INTO article
(id, author_id, category_id, title, summary, content_md, cover_image, status, is_top, view_count, like_count, comment_count, published_at)
VALUES
(1, 1, 1, '第一篇公开文章', '这是一篇用于测试公开查询接口的文章摘要。', '# 第一篇公开文章\n\n这里是 Markdown 正文内容。', NULL, 'published', 0, 12, 0, 0, NOW()),
(2, 1, 1, '草稿文章', '这篇不应该出现在前台。', '# 草稿内容', NULL, 'draft', 0, 0, 0, 0, NULL),
(3, 1, 1, '下架文章', '这篇也不应该出现在前台。', '# 下架内容', NULL, 'hidden', 0, 0, 0, 0, NULL);

INSERT INTO article_tag
(article_id, tag_id)
VALUES
(1, 1),
(1, 2);
```

## 未完成内容

按后续开发顺序：

1. 前端项目
   - Vue 3 + Vite + TypeScript 工程
   - 前台首页
   - 文章列表页
   - 文章详情页
   - 分类筛选页
   - 标签筛选页
   - 搜索页
   - 移动端基础适配

2. 登录和权限版本
   - 登录页
   - JWT 登录完整联调
   - 登录状态保存
   - 退出登录
   - 前端路由权限拦截
   - 后端管理接口权限校验
   - 登录页小人微交互

3. 后台文章管理版本
   - 后台首页
   - 文章管理列表
   - 新建文章
   - 编辑文章
   - 保存草稿
   - 预览文章
   - 发布文章
   - 删除文章
   - Markdown 编辑器

4. 分类和标签管理版本
   - 分类新增、编辑、删除
   - 标签新增、编辑、删除
   - 分类名称重复校验
   - 标签名称重复校验
   - 文章绑定分类
   - 文章绑定多个标签

5. 评论管理版本
   - 文章详情页评论展示
   - 评论列表
   - 评论审核
   - 评论隐藏
   - 评论删除
   - 评论内容安全过滤

6. 搜索和阅读体验优化版本
   - 更完整的文章搜索
   - 文章目录
   - 代码高亮
   - 返回顶部
   - 阅读量统计
   - 上一篇 / 下一篇
   - 空状态和加载状态优化

7. V1.0 展示版本
   - 前台展示完整
   - 后台管理完整
   - 权限控制完整
   - 发布流程完整
   - 移动端适配完成
   - 项目可以部署和演示

## 当前状态

当前版本适合作为 V0.1 后端公开查询能力的起点。前台页面和后台管理还未开始，后续应继续按版本顺序开发，避免提前实现复杂后台或扩展功能。
