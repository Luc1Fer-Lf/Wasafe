# Wasafe 项目部署指南

**版本：** v1.0.0  
**最后更新：** 2026年4月16日  
**适用环境：** Ubuntu 22.04 LTS（其他Linux发行版可参考）

## 一、前置要求

### 1.1 服务器最低配置
- **CPU：** 2核（推荐4核）
- **内存：** 4GB（推荐8GB）
- **硬盘：** 20GB可用空间（推荐50GB）
- **操作系统：** Ubuntu 22.04 LTS（或CentOS 8+）
- **网络：** 公网IP，带宽≥5Mbps

### 1.2 软件依赖
- **Docker：** 24.0+（支持BuildKit）
- **Docker Compose：** v2.20+
- **Git：** 2.40+
- **Java 17（仅本地开发需要）**
- **Maven 3.9+（仅本地开发需要）**

## 二、环境准备

### 2.1 安装 Docker 与 Docker Compose（Ubuntu 22.04）

```bash
# 1. 卸载旧版本（如有）
sudo apt-get remove docker docker-engine docker.io containerd runc

# 2. 安装依赖包
sudo apt-get update
sudo apt-get install -y \
    ca-certificates \
    curl \
    gnupg \
    lsb-release

# 3. 添加 Docker 官方 GPG 密钥
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# 4. 设置稳定版仓库
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 5. 安装 Docker Engine
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

# 6. 验证安装
sudo docker --version
sudo docker compose version

# 7. 将当前用户加入 docker 组（避免每次使用 sudo）
sudo usermod -aG docker $USER
# 注意：需要重新登录或执行以下命令使组权限生效
newgrp docker
```

### 2.2 安全组/防火墙配置

如果使用云服务器（阿里云、腾讯云、AWS等），需要在安全组中放行以下端口：

| 端口 | 协议 | 服务 | 访问范围 | 说明 |
|------|------|------|----------|------|
| 8080 | TCP | wasafe-gateway | 0.0.0.0/0 | 对外API网关端口 |
| 80   | TCP | wasafe-frontend（预留） | 0.0.0.0/0 | 前端服务（二期） |
| 443  | TCP | HTTPS（预留） | 0.0.0.0/0 | SSL加密访问 |
| 8848 | TCP | nacos | 内网/受限IP | Nacos控制台（建议限制） |
| 15672 | TCP | rabbitmq | 内网/受限IP | RabbitMQ管理界面 |
| 9001 | TCP | minio | 内网/受限IP | MinIO控制台 |
| 3306 | TCP | mysql | 内网/本机 | 数据库（仅容器间访问） |
| 6379 | TCP | redis | 内网/本机 | Redis（仅容器间访问） |
| 9200 | TCP | elasticsearch | 内网/本机 | Elasticsearch API |
| 22   | TCP | SSH | 受限IP | 服务器管理 |

**建议：** 生产环境中，仅开放8080（网关）、80（前端）、443（HTTPS）和22（SSH）端口，其他端口应限制为内网访问。

### 2.3 设置环境变量文件

在项目根目录创建 `.env` 文件，设置敏感信息：

```bash
cd /opt/wasafe  # 假设项目部署目录
cat > .env << EOF
# MySQL 配置
MYSQL_ROOT_PASSWORD=wasafe_root_secure_password_123
MYSQL_PASSWORD=wasafe_user_secure_password_123

# Redis 配置
REDIS_PASSWORD=wasafe_redis_secure_password_123

# RabbitMQ 配置
RABBITMQ_USER=wasafe
RABBITMQ_PASSWORD=wasafe_rabbitmq_secure_password_123

# MinIO 配置
MINIO_ROOT_USER=wasafe
MINIO_ROOT_PASSWORD=wasafe_minio_secure_password_123456

# Nacos 认证
NACOS_AUTH_KEY=wasafe
NACOS_AUTH_VALUE=wasafe_nacos_secure_secret_123

# JWT 签名密钥（用于微服务间共享）
JWT_SECRET_KEY=wasafe_jwt_secure_secret_key_change_in_production_1234567890

# 注意：生产环境请使用更复杂的密码，并定期更换
EOF

# 设置文件权限，防止密码泄露
chmod 600 .env
```

## 三、部署步骤

### 3.1 获取项目代码

```bash
# 1. 切换到部署目录
cd /opt

# 2. 克隆项目（使用你的仓库地址）
git clone https://github.com/your-org/wasafe.git
cd wasafe

# 3. 切换到稳定分支（如 release/v1.0）
git checkout release/v1.0

# 4. 确认项目结构
ls -la
```

### 3.2 初始化数据库

项目首次启动时，MySQL容器会自动执行 `docs/database-schema.sql` 初始化脚本。

如果需要手动初始化：

```bash
# 进入MySQL容器
docker exec -it wasafe-mysql mysql -uroot -p

# 输入 .env 中设置的 MYSQL_ROOT_PASSWORD
# 执行建表语句
mysql> source /docker-entrypoint-initdb.d/init.sql;
mysql> exit
```

### 3.3 启动所有服务

```bash
# 1. 在项目根目录执行（后台启动）
docker compose up -d

# 2. 查看启动状态
docker compose ps

# 3. 查看实时日志
docker compose logs -f

# 4. 查看特定服务日志
docker compose logs -f wasafe-core
docker compose logs -f wasafe-executor
```

### 3.4 验证服务状态

```bash
# 1. 检查所有容器是否健康
docker compose ps --format "table {{.Name}}\t{{.Status}}\t{{.Ports}}"

# 2. 检查网关服务
curl -f http://localhost:8080/actuator/health
# 预期输出：{"status":"UP"}

# 3. 检查Nacos服务注册
curl -f http://localhost:8848/nacos/v1/ns/service/list
# 应能看到 wasafe-auth, wasafe-core, wasafe-gateway 等服务

# 4. 测试API网关连通性
curl -f http://localhost:8080/api/v1/test/ping
# 预期输出：{"code":200,"message":"success","data":"pong"}

# 5. 检查MinIO
curl -f http://localhost:9000/minio/health/live
# 预期输出：{"status":"ok"}

# 6. 检查Elasticsearch
curl -f http://localhost:9200/_cluster/health
# 预期输出包含 "status":"yellow" 或 "green"
```

### 3.5 创建初始管理员账号

```bash
# 方法1：通过API（需要服务完全启动后）
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123",
    "email": "admin@wasafe.local",
    "role": "ADMIN"
  }'

# 方法2：直接操作数据库
docker exec -it wasafe-mysql mysql -uroot -p wasafe
# 输入密码后执行：
# INSERT INTO `user` (`username`, `password_hash`, `email`, `role`, `status`) 
# VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@wasafe.local', 'ADMIN', 1);
# 密码 admin123 的BCrypt哈希值已预置在 database-schema.sql 中
```

## 四、日常运维命令

### 4.1 服务管理

```bash
# 启动所有服务
docker compose up -d

# 停止所有服务
docker compose down

# 停止并删除所有数据卷（⚠️危险：数据会丢失）
docker compose down -v

# 重启单个服务
docker compose restart wasafe-core

# 重新构建并启动服务（代码更新后）
docker compose up -d --build wasafe-core

# 查看服务资源使用情况
docker stats --format "table {{.Name}}\t{{.CPUPerc}}\t{{.MemUsage}}"
```

### 4.2 日志管理

```bash
# 查看所有服务日志（实时）
docker compose logs -f

# 查看最近100行日志
docker compose logs --tail=100

# 查看特定时间段日志
docker compose logs --since 1h
docker compose logs --until "2026-04-16T12:00:00"

# 导出日志到文件
docker compose logs > wasafe-logs-$(date +%Y%m%d).log

# 清理容器日志（释放磁盘空间）
sudo sh -c 'truncate -s 0 /var/lib/docker/containers/*/*-json.log'
```

### 4.3 备份与恢复

```bash
# 备份MySQL数据
docker exec wasafe-mysql mysqldump -uroot -p${MYSQL_ROOT_PASSWORD} --all-databases > backup-$(date +%Y%m%d).sql

# 恢复MySQL数据
docker exec -i wasafe-mysql mysql -uroot -p${MYSQL_ROOT_PASSWORD} < backup-20260416.sql

# 备份Redis数据
docker exec wasafe-redis redis-cli -a ${REDIS_PASSWORD} --rdb dump.rdb
docker cp wasafe-redis:/data/dump.rdb ./redis-backup-$(date +%Y%m%d).rdb

# 备份MinIO数据（直接备份数据卷）
docker run --rm -v wasafe_minio-data:/data -v $(pwd):/backup alpine tar czf /backup/minio-backup-$(date +%Y%m%d).tar.gz /data
```

## 五、常见问题排查

### 5.1 服务启动失败

**问题：** `docker compose up` 失败，容器不断重启

**排查步骤：**
1. 查看具体错误日志：
   ```bash
   docker compose logs --tail=50 [service_name]
   ```
2. 检查端口冲突：
   ```bash
   sudo netstat -tulpn | grep :8080  # 检查网关端口
   sudo netstat -tulpn | grep :8848  # 检查Nacos端口
   ```
3. 检查内存是否不足：
   ```bash
   free -h
   docker stats --no-stream
   ```
4. 检查磁盘空间：
   ```bash
   df -h
   docker system df
   ```

**解决方案：**
- 端口冲突：修改 `docker-compose.yml` 中的端口映射，或停止占用端口的进程。
- 内存不足：调整容器内存限制（`mem_limit`），或增加服务器内存。
- 磁盘不足：清理Docker镜像和容器：`docker system prune -a`

### 5.2 MySQL连接失败

**错误信息：** `SQLException: Access denied for user 'wasafe'@'172.20.0.x'`

**解决方案：**
1. 检查环境变量是否正确设置：
   ```bash
   docker exec wasafe-mysql env | grep MYSQL
   ```
2. 进入MySQL容器手动创建用户：
   ```bash
   docker exec -it wasafe-mysql mysql -uroot -p
   # 执行：CREATE USER 'wasafe'@'%' IDENTIFIED BY 'your_password';
   # 执行：GRANT ALL PRIVILEGES ON wasafe.* TO 'wasafe'@'%';
   # 执行：FLUSH PRIVILEGES;
   ```

### 5.3 Nacos服务注册失败

**错误信息：** `failed to req API:/nacos/v1/ns/instance after all servers`

**排查步骤：**
1. 检查Nacos是否健康：
   ```bash
   curl -f http://localhost:8848/nacos/v1/ns/service/list
   ```
2. 检查微服务配置：
   ```bash
   docker exec wasafe-core cat /app/config/application-dev.yml | grep nacos
   ```
3. 查看Nacos日志：
   ```bash
   docker compose logs --tail=100 nacos
   ```

**解决方案：**
- 等待Nacos完全启动（首次启动较慢，约1-2分钟）。
- 检查 `bootstrap.yml` 中的 `spring.cloud.nacos.discovery.server-addr` 配置。
- 确认网络连通性：`docker exec wasafe-core ping nacos`

### 5.4 RabbitMQ连接失败

**错误信息：** `Channel shutdown: connection error`

**解决方案：**
1. 检查RabbitMQ管理界面：`http://服务器IP:15672`（用户名/密码见.env文件）
2. 重启RabbitMQ服务：
   ```bash
   docker compose restart rabbitmq
   ```
3. 清除RabbitMQ数据（⚠️会丢失消息）：
   ```bash
   docker compose stop rabbitmq
   docker volume rm wasafe_rabbitmq-data
   docker compose up -d rabbitmq
   ```

### 5.5 执行器无法下载Wasm文件

**错误信息：** `Minio operation failed: Connection refused`

**排查步骤：**
1. 检查MinIO服务状态：
   ```bash
   curl -f http://localhost:9000/minio/health/live
   ```
2. 检查网络连通性：
   ```bash
   docker exec wasafe-executor curl -f http://minio:9000
   ```
3. 检查MinIO凭据：
   ```bash
   docker exec wasafe-executor env | grep MINIO
   ```

**解决方案：**
- 确认MinIO容器已启动：`docker compose ps | grep minio`
- 检查 `wasafe-core` 和 `wasafe-executor` 中的 `MINIO_ENDPOINT` 配置。
- 确认MinIO桶已创建（首次使用需通过控制台创建 `wasm-files` 桶）。

## 六、性能优化建议

### 6.1 内存优化（针对2C4G服务器）

```yaml
# 在 docker-compose.yml 中调整以下参数：
# 微服务：mem_limit: 256m-384m
# MySQL：innodb_buffer_pool_size=128M（默认256M）
# Elasticsearch：ES_JAVA_OPTS=-Xms256m -Xmx256m（默认512m）
# 可考虑移除 Elasticsearch 或使用外部服务
```

### 6.2 数据库优化

```sql
-- 增加关键索引
CREATE INDEX idx_execution_user_status ON execution_task(trigger_user_id, status, created_at);
CREATE INDEX idx_plugin_uuid_version ON plugin(plugin_uuid, version DESC);

-- 定期清理历史数据（添加到 crontab）
DELETE FROM execution_task WHERE created_at < DATE_SUB(NOW(), INTERVAL 90 DAY);
```

### 6.3 监控告警

```bash
# 安装 cAdvisor + Prometheus + Grafana（可选）
# 监控容器资源使用率
docker run -d \
  --name=cadvisor \
  --restart=unless-stopped \
  -p 8088:8080 \
  -v /:/rootfs:ro \
  -v /var/run:/var/run:ro \
  -v /sys:/sys:ro \
  -v /var/lib/docker/:/var/lib/docker:ro \
  google/cadvisor:latest
```

## 七、升级与回滚

### 7.1 版本升级

```bash
# 1. 拉取最新代码
git pull origin release/v1.1

# 2. 备份当前数据
./scripts/backup.sh  # 需要创建备份脚本

# 3. 重新构建并启动
docker compose up -d --build

# 4. 验证新版本
curl -f http://localhost:8080/actuator/info | grep version
```

### 7.2 版本回滚

```bash
# 1. 切换到旧版本
git checkout release/v1.0

# 2. 恢复数据备份
./scripts/restore.sh backup-20260416.sql

# 3. 重启服务
docker compose up -d --build
```

## 八、联系支持

- **项目文档：** `docs/` 目录
- **问题反馈：** GitHub Issues
- **紧急联络：** 运维团队邮件/钉钉群

**记住：**
1. 生产环境部署前，务必在测试环境验证。
2. 所有密码必须使用强密码，并定期更换。
3. 定期备份关键数据（数据库、对象存储）。
4. 监控服务运行状态，设置关键指标告警。