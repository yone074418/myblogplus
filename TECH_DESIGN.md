# TECH_DESIGN.md

# 1. 技术栈选择

- 项目类型：
  - 个人博客前后端分离项目。
  - 前台用于文章展示和阅读。
  - 后台用于文章、分类、标签、评论等内容管理。
  - 系统根据用户登录状态和角色权限判断可执行操作。
  - 管理员只是高权限用户，具体权限判断由系统完成。

- 前端技术栈：
  - Vue 3
  - Vite
  - TypeScript
  - Vue Router
  - Pinia
  - Tailwind CSS
  - Element Plus
  - Axios
  - Markdown 编辑器
  - Markdown 渲染插件
  - 代码高亮插件

- 后端技术栈：
  - Spring Boot
  - MyBatis Plus
  - Spring Security
  - JWT
  - MySQL
  - Redis，可选
  - Lombok
  - Maven

- 数据库选择：
  - MySQL
  - 用于存储用户、文章、分类、标签、评论等核心数据。
  - Redis 可选，用于缓存登录状态、热门文章、文章阅读量等数据。
  - 初始版本可以先不使用 Redis，等功能稳定后再加入。

- 推荐技术组合：
  - 前端：Vue 3 + Vite + TypeScript + Pinia + Vue Router + Tailwind CSS + Element Plus
  - 后端：Spring Boot + MyBatis Plus + Spring Security + JWT
  - 数据库：MySQL
  - 缓存：Redis，可选
  - 接口风格：RESTful API

- 主要依赖说明：
  - Vue Router：负责前台页面和后台页面路由管理。
  - Pinia：负责用户信息、登录状态、文章状态等全局数据管理。
  - Axios：负责前端请求后端接口。
  - Element Plus：用于后台表格、表单、弹窗、按钮等组件。
  - Tailwind CSS：用于前台页面和登录页的个性化样式。
  - Spring Security：负责后端权限认证。
  - JWT：用于登录后身份令牌校验。
  - MyBatis Plus：用于简化数据库增删改查。
  - MySQL：保存系统核心业务数据。

# 2. 项目结构

- 项目整体结构：

```txt
blog-project
├── blog-frontend
└── blog-backend
```

- 前端项目结构：

```txt
blog-frontend
├── public
├── src
│   ├── api
│   │   ├── authApi.ts
│   │   ├── articleApi.ts
│   │   ├── categoryApi.ts
│   │   ├── tagApi.ts
│   │   └── commentApi.ts
│   ├── assets
│   │   └── styles
│   │       └── main.css
│   ├── components
│   │   ├── common
│   │   │   ├── AppHeader.vue
│   │   │   ├── AppFooter.vue
│   │   │   ├── EmptyState.vue
│   │   │   └── ConfirmDialog.vue
│   │   ├── blog
│   │   │   ├── ArticleCard.vue
│   │   │   ├── ArticleList.vue
│   │   │   ├── CategoryList.vue
│   │   │   └── TagList.vue
│   │   ├── login
│   │   │   └── MascotLogin.vue
│   │   └── editor
│   │       ├── MarkdownEditor.vue
│   │       └── MarkdownPreview.vue
│   ├── layouts
│   │   ├── BlogLayout.vue
│   │   └── AdminLayout.vue
│   ├── pages
│   │   ├── blog
│   │   │   ├── Home.vue
│   │   │   ├── ArticleDetail.vue
│   │   │   ├── CategoryArticles.vue
│   │   │   ├── TagArticles.vue
│   │   │   └── Search.vue
│   │   ├── auth
│   │   │   └── Login.vue
│   │   └── admin
│   │       ├── Dashboard.vue
│   │       ├── ArticleManage.vue
│   │       ├── ArticleEdit.vue
│   │       ├── CategoryManage.vue
│   │       ├── TagManage.vue
│   │       └── CommentManage.vue
│   ├── router
│   │   └── index.ts
│   ├── stores
│   │   ├── userStore.ts
│   │   ├── articleStore.ts
│   │   └── settingStore.ts
│   ├── types
│   │   └── index.ts
│   ├── utils
│   │   ├── request.ts
│   │   ├── auth.ts
│   │   ├── markdown.ts
│   │   └── date.ts
│   ├── App.vue
│   └── main.ts
├── package.json
└── vite.config.ts
```

- 前端目录说明：
  - `api`：存放接口请求方法。
  - `components`：存放通用组件和业务组件。
  - `layouts`：存放前台布局和后台布局。
  - `pages/blog`：存放博客前台页面。
  - `pages/auth`：存放登录页面。
  - `pages/admin`：存放后台管理页面。
  - `router`：配置前台和后台路由。
  - `stores`：使用 Pinia 管理全局状态。
  - `types`：存放 TypeScript 类型定义。
  - `utils`：存放请求封装、权限处理、Markdown 渲染、日期处理等工具方法。

- 后端项目结构：

```txt
blog-backend
├── src
│   └── main
│       ├── java
│       │   └── com.example.blog
│       │       ├── BlogApplication.java
│       │       ├── common
│       │       │   ├── Result.java
│       │       │   ├── PageResult.java
│       │       │   └── ErrorCode.java
│       │       ├── config
│       │       │   ├── SecurityConfig.java
│       │       │   ├── CorsConfig.java
│       │       │   └── MyBatisPlusConfig.java
│       │       ├── controller
│       │       │   ├── AuthController.java
│       │       │   ├── ArticleController.java
│       │       │   ├── CategoryController.java
│       │       │   ├── TagController.java
│       │       │   └── CommentController.java
│       │       ├── service
│       │       │   ├── AuthService.java
│       │       │   ├── ArticleService.java
│       │       │   ├── CategoryService.java
│       │       │   ├── TagService.java
│       │       │   └── CommentService.java
│       │       ├── service
│       │       │   └── impl
│       │       │       ├── AuthServiceImpl.java
│       │       │       ├── ArticleServiceImpl.java
│       │       │       ├── CategoryServiceImpl.java
│       │       │       ├── TagServiceImpl.java
│       │       │       └── CommentServiceImpl.java
│       │       ├── mapper
│       │       │   ├── UserMapper.java
│       │       │   ├── ArticleMapper.java
│       │       │   ├── CategoryMapper.java
│       │       │   ├── TagMapper.java
│       │       │   ├── ArticleTagMapper.java
│       │       │   └── CommentMapper.java
│       │       ├── entity
│       │       │   ├── User.java
│       │       │   ├── Article.java
│       │       │   ├── Category.java
│       │       │   ├── Tag.java
│       │       │   ├── ArticleTag.java
│       │       │   └── Comment.java
│       │       ├── dto
│       │       │   ├── LoginDTO.java
│       │       │   ├── ArticleSaveDTO.java
│       │       │   ├── CategoryDTO.java
│       │       │   ├── TagDTO.java
│       │       │   └── CommentDTO.java
│       │       ├── vo
│       │       │   ├── LoginVO.java
│       │       │   ├── ArticleVO.java
│       │       │   ├── ArticleDetailVO.java
│       │       │   ├── CategoryVO.java
│       │       │   ├── TagVO.java
│       │       │   └── CommentVO.java
│       │       ├── security
│       │       │   ├── JwtAuthenticationFilter.java
│       │       │   ├── JwtUtil.java
│       │       │   └── LoginUser.java
│       │       └── exception
│       │           ├── GlobalExceptionHandler.java
│       │           └── BusinessException.java
│       └── resources
│           ├── mapper
│           │   ├── UserMapper.xml
│           │   ├── ArticleMapper.xml
│           │   ├── CategoryMapper.xml
│           │   ├── TagMapper.xml
│           │   └── CommentMapper.xml
│           └── application.yml
├── pom.xml
└── README.md
```

- 后端目录说明：
  - `controller`：接收前端请求。
  - `service`：处理业务逻辑。
  - `mapper`：数据库访问层。
  - `entity`：数据库实体类。
  - `dto`：前端传给后端的数据对象。
  - `vo`：后端返回给前端的数据对象。
  - `security`：登录认证和权限校验相关代码。
  - `config`：项目配置。
  - `common`：统一返回结果、分页结果、错误码等。
  - `exception`：统一异常处理。

- 核心数据库表：
  - `user`：用户表。
  - `article`：文章表。
  - `category`：分类表。
  - `tag`：标签表。
  - `article_tag`：文章标签关联表。
  - `comment`：评论表。

# 3. 关键技术点

- 权限识别与访问控制：
  - 系统需要根据用户登录状态和角色自动判断权限。
  - 未登录用户只能访问前台公开页面。
  - 未登录用户不能访问后台页面。
  - 未登录用户不能调用新增、编辑、删除等后台接口。
  - 管理员拥有最高权限，可以管理文章、分类、标签和评论。
  - 权限判断不能只依赖前端隐藏按钮。
  - 前端负责路由拦截和页面显示控制。
  - 后端负责接口级权限校验。
  - 所有后台接口都必须校验 JWT 和角色权限。

- 登录认证：
  - 用户登录成功后，后端生成 JWT。
  - 前端保存 Token。
  - 前端每次请求后台接口时，在请求头中携带 Token。
  - 后端通过过滤器解析 Token，识别用户身份。
  - Token 无效或过期时，系统拒绝访问并要求重新登录。
  - 退出登录时，前端清除 Token 和用户信息。

- 文章状态管理：
  - 文章需要支持不同状态。
  - 草稿：只允许管理员在后台查看和编辑。
  - 已发布：允许前台访客查看。
  - 下架：前台不可见，后台可见。
  - 前台文章列表只能查询已发布文章。
  - 后台文章管理可以查询所有状态文章。
  - 发布文章时必须校验标题和正文不能为空。

- 写文章流程：
  - 写文章、保存草稿、预览、发布是核心流程。
  - 保存草稿时不要求内容完全完整。
  - 发布文章时必须校验必要字段。
  - 预览文章时应尽量接近前台真实展示效果。
  - 用户离开编辑页面前，如果内容未保存，需要提醒。
  - 发布失败时不能丢失用户已输入内容。

- Markdown 编辑与渲染：
  - 后台写文章使用 Markdown 编辑器。
  - 数据库存储 Markdown 原文。
  - 前台文章详情页渲染 Markdown。
  - 代码块需要支持高亮。
  - Markdown 渲染时需要防止 XSS。
  - 不要直接渲染未经过滤的 HTML。
  - 移动端代码块不能撑破页面。

- 分类和标签关系：
  - 一篇文章只能属于一个分类。
  - 一篇文章可以绑定多个标签。
  - 分类和文章是一对多关系。
  - 标签和文章是多对多关系。
  - 多对多关系通过 `article_tag` 表维护。
  - 删除标签时，需要同步删除文章标签关联数据。
  - 删除分类时，如果分类下存在文章，需要提示用户处理。

- 评论安全与审核：
  - 评论内容需要过滤危险字符，防止 XSS。
  - 评论可以设置状态：待审核、已通过、已隐藏。
  - 前台只展示已通过评论。
  - 管理员可以删除或隐藏评论。
  - 如果后续开放访客评论，需要增加频率限制，防止垃圾评论。

- 前端登录页微交互：
  - 登录页使用现代极简风格。
  - 登录页加入卡通小人或吉祥物。
  - 鼠标移动时，小人眼睛可以跟随鼠标。
  - 账号输入框聚焦时，小人看向输入框。
  - 密码输入框聚焦时，小人闭眼、遮眼或转头。
  - 登录失败时，小人可以出现轻微摇头或错误反馈。
  - 动画应使用 CSS、SVG 或少量 JavaScript 实现。
  - 动画不能影响登录表单的可用性。

- 前后端接口设计：
  - 接口采用 RESTful 风格。
  - 前台公开接口不需要登录。
  - 后台管理接口必须登录。
  - 删除、修改、新增接口必须校验管理员权限。
  - 后端返回统一结果格式。
  - 列表接口需要支持分页。
  - 查询接口需要支持关键词、分类、标签、状态等条件。

- 统一返回格式：
  - 后端接口返回统一结构。

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

- 分页返回格式：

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

- 前端路由控制：
  - 前台页面可以公开访问。
  - 后台页面需要登录后访问。
  - 路由守卫需要判断 Token 是否存在。
  - 如果访问后台页面但未登录，跳转登录页。
  - 如果登录后访问登录页，可以跳转后台首页。
  - 页面按钮也需要根据权限显示或隐藏。

- 数据安全：
  - 密码必须加密存储，不能明文保存。
  - 后端使用 BCrypt 等方式加密密码。
  - 后台接口必须校验权限。
  - 文章和评论内容需要做 XSS 防护。
  - 数据库操作需要防止 SQL 注入。
  - 删除文章、删除评论等危险操作需要二次确认。
  - 文件上传功能如果后续实现，需要限制文件类型和大小。

- 页面体验：
  - 前台页面要简洁大气，突出阅读体验。
  - 后台页面要轻量，不要做成复杂管理系统。
  - 文章编辑页要突出编辑器。
  - 保存草稿、预览、发布按钮要明显。
  - 表格字段不要过多。
  - 空状态、加载状态、错误状态都要有明确提示。
  - 移动端需要保证文章阅读体验。

- 性能注意事项：
  - 文章列表需要分页查询。
  - 评论列表需要分页查询。
  - 首页不要一次性加载过多内容。
  - 图片需要控制大小。
  - 阅读量统计不要频繁直接写数据库，可后续使用 Redis 优化。
  - 搜索功能前期可以使用 SQL 模糊查询，后续可接入全文搜索。

- 后续扩展预留：
  - 后续可以增加普通用户系统。
  - 后续可以增加点赞、收藏、关注功能。
  - 后续可以增加图片上传和文件管理。
  - 后续可以增加友链管理。
  - 后续可以增加网站配置管理。
  - 后续可以增加主题切换和暗黑模式。
  - 后续可以增加 SEO、RSS 和站点地图。