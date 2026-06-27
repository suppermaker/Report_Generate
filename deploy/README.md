# Deploy Environment

这个目录用于启动 ReportGenerate 的本地或部署依赖环境。

## Services

- MySQL: 业务元数据存储
- Redis: 缓存、分布式锁、轻量任务队列
- MinIO: 模板、参考文档、生成报告和预览文件对象存储
- MinIO Init: 自动创建默认 bucket

MyBatis 是应用内的 Java 持久层框架，不是独立运行的 Docker 服务，因此不在 Compose 中单独启动。

## Usage

```bash
cd deploy
cp .env.example .env
docker compose --env-file .env -f docker-compose-env.yml up -d
```

查看服务状态：

```bash
docker compose --env-file .env -f docker-compose-env.yml ps
```

停止服务：

```bash
docker compose --env-file .env -f docker-compose-env.yml down
```

停止并删除数据卷：

```bash
docker compose --env-file .env -f docker-compose-env.yml down -v
```

## Application Environment

应用启动时可使用以下配置连接 Compose 环境：

```bash
export DB_URL='jdbc:mysql://localhost:3306/report_generate?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai'
export DB_USERNAME=report
export DB_PASSWORD=report
export REDIS_HOST=localhost
export REDIS_PORT=6379
export MINIO_ENDPOINT=http://localhost:9000
export MINIO_ACCESS_KEY=minioadmin
export MINIO_SECRET_KEY=minioadmin
export MINIO_BUCKET=report-generate
```

MinIO Console:

```text
http://localhost:9001
```

