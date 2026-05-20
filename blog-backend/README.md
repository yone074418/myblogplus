# Blog Backend

Spring Boot backend for the personal blog project.

## Run

Set database environment variables if your local MySQL settings differ:

```powershell
$env:BLOG_DB_URL="jdbc:mysql://localhost:3306/vibecoding-myblog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
$env:BLOG_DB_USERNAME="root"
$env:BLOG_DB_PASSWORD="1234"
$env:BLOG_REDIS_HOST="127.0.0.1"
$env:BLOG_REDIS_PORT="6379"
$env:BLOG_REDIS_DATABASE="0"
$env:BLOG_REDIS_PASSWORD=""
mvn spring-boot:run
```

The database schema is in `src/main/resources/db/schema.sql`.

Redis connectivity can be checked after startup:

```powershell
Invoke-RestMethod http://127.0.0.1:8080/api/health/redis
```
