# MyBlog Docker 部署完整指南

## 📋 目录

- [前置要求](#前置要求)
- [本地构建和测试](#本地构建和测试)
- [服务器部署步骤](#服务器部署步骤)
- [配置说明](#配置说明)
- [常用运维命令](#常用运维命令)
- [故障排查](#故障排查)
- [安全建议](#安全建议)

---

## 🔧 前置要求

### 1. 服务器上需要安装的软件

```bash
# Docker (版本 20.10+)
docker --version

# Docker Compose (版本 2.0+)
docker compose version
```

### 2. 安装 Docker 和 Docker Compose（如果未安装）

#### Ubuntu/Debian:
```bash
# 安装 Docker
curl -fsSL https://get.docker.com | sh
sudo systemctl start docker
sudo systemctl enable docker

# 安装 Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

#### CentOS/RHEL:
```bash
# 安装 Docker
sudo yum install -y yum-utils
sudo yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
sudo yum install -y docker-ce docker-ce-cli containerd.io
sudo systemctl start docker
sudo systemctl enable docker

# 安装 Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

---

## 🏗️ 本地构建和测试

### 方式一：使用 Docker Compose（推荐）

在本地测试整个应用栈（MySQL + Redis + MyBlog）：

```bash
# 在项目根目录执行
docker compose up -d

# 查看日志
docker compose logs -f myblog

# 停止服务
docker compose down
```

### 方式二：仅构建镜像

```bash
# 构建 Docker 镜像
docker build -t myblog:latest .

# 运行容器（需要外部 MySQL 和 Redis）
docker run -d \
  --name myblog-app \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://your-mysql-host:3306/blog?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=your-password \
  -e SPRING_REDIS_HOST=your-redis-host \
  -e SPRING_REDIS_PORT=6379 \
  -v ./uploads:/app/uploads \
  -v ./logs:/app/logs \
  myblog:latest
```

---

## 🚀 服务器部署步骤

### 第一步：准备服务器环境

```bash
# 1. 创建部署目录
mkdir -p /opt/myblog
cd /opt/myblog

# 2. 上传项目文件到服务器（选择以下任一方式）

# 方式 A：使用 Git
git clone <your-repository-url> /opt/myblog

# 方式 B：使用 SCP 从本地上传
# 在本地执行：
scp -r C:\Users\李佳兴\IdeaProjects\myblog/* user@your-server-ip:/opt/myblog/

# 方式 C：使用 Docker Hub（推荐，见下方详细说明）
```

### 第二步：配置环境变量（重要！）

创建 `.env` 文件来管理敏感信息：

```bash
cd /opt/myblog
cat > .env << 'EOF'
# ============================================
# 数据库配置
# ============================================
MYSQL_ROOT_PASSWORD=your-strong-root-password
MYSQL_DATABASE=blog
MYSQL_USER=myblog
MYSQL_PASSWORD=your-strong-myblog-password

# ============================================
# AI API 密钥（从 application.yaml 中获取）
# ============================================
DASHSCOPE_API_KEY=sk-29defbd452134b6689e5ee9eae3fb77c
DEEPSEEK_API_KEY=sk-b2c6a20763ec4f488b320752605ec56f

# ============================================
# JWT 密钥
# ============================================
JWT_SECRET=your-jwt-secret-key-change-this

# ============================================
# 时区
# ============================================
TZ=Asia/Shanghai
EOF

# 设置权限（仅 root 可读）
chmod 600 .env
```

### 第三步：修改 docker-compose.yml（可选）

如果需要调整端口或资源配置，编辑 `docker-compose.yml`：

```yaml
# 主要关注点：
# 1. 端口映射（第 18, 43, 79 行）
ports:
  - "8080:8080"  # 可改为 "80:8080" 直接访问 80 端口

# 2. 资源限制（第 91-98 行）
deploy:
  resources:
    limits:
      cpus: '2.0'      # 根据服务器配置调整
      memory: 1G       # 根据服务器配置调整
```

### 第四步：启动服务

```bash
# 1. 拉取最新代码（如果使用 Git）
git pull

# 2. 启动所有服务（后台运行）
docker compose up -d

# 3. 查看服务状态
docker compose ps

# 4. 查看应用日志
docker compose logs -f myblog

# 5. 等待健康检查通过（约 60-90 秒）
docker compose ps
# 确保所有服务的 STATUS 列显示 "healthy"
```

### 第五步：验证部署

```bash
# 1. 检查服务是否正常运行
curl http://localhost:8080/actuator/health

# 预期输出：
# {"status":"UP"}

# 2. 测试 API 接口
curl http://localhost:8080/api/posts

# 3. 查看容器日志
docker compose logs myblog

# 4. 检查数据库初始化
docker exec -it myblog-mysql mysql -u myblog -p blog -e "SHOW TABLES;"
```

### 第六步：配置防火墙和安全组

```bash
# Ubuntu (UFW)
sudo ufw allow 8080/tcp
sudo ufw reload

# CentOS (firewalld)
sudo firewall-cmd --permanent --add-port=8080/tcp
sudo firewall-cmd --reload

# 云服务器（阿里云/腾讯云/AWS等）
# 在控制台的安全组规则中添加：
# - 协议：TCP
# - 端口：8080
# - 源：0.0.0.0/0（或指定 IP）
```

---

## ⚙️ 配置说明

### 核心配置文件

| 文件 | 用途 | 是否需要修改 |
|------|------|-------------|
| `Dockerfile` | 定义镜像构建过程 | ❌ 无需修改 |
| `docker-compose.yml` | 定义服务编排 | ✅ 根据需要调整端口和资源 |
| `.env` | 环境变量（敏感信息） | ✅ **必须配置** |
| `application-prod.yaml` | 生产环境配置 | ❌ 已通过环境变量覆盖 |

### 关键环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `SPRING_DATASOURCE_URL` | 数据库连接地址 | `jdbc:mysql://mysql:3306/blog...` |
| `SPRING_DATASOURCE_USERNAME` | 数据库用户名 | `myblog` |
| `SPRING_DATASOURCE_PASSWORD` | 数据库密码 | 从 `.env` 读取 |
| `SPRING_REDIS_HOST` | Redis 主机 | `redis` |
| `SPRING_REDIS_PORT` | Redis 端口 | `6379` |
| `DASHSCOPE_API_KEY` | 通义千问 API Key | 从 `.env` 读取 |
| `JAVA_OPTS` | JVM 参数 | `-Xms256m -Xmx512m ...` |

### 数据持久化

以下数据通过 Docker Volume 持久化，**不会因容器重启而丢失**：

```yaml
volumes:
  mysql-data:    # MySQL 数据文件
  redis-data:    # Redis 数据文件
  ./uploads:     # 用户上传的文件（头像、封面等）
  ./logs:        # 应用日志
```

---

## 🛠️ 常用运维命令

### 服务管理

```bash
# 启动服务
docker compose up -d

# 停止服务
docker compose down

# 重启服务
docker compose restart

# 重启单个服务
docker compose restart myblog

# 查看服务状态
docker compose ps

# 查看实时日志
docker compose logs -f myblog

# 查看最近 100 行日志
docker compose logs --tail=100 myblog
```

### 更新部署

```bash
# 方式 1：重新构建并部署（代码修改后）
git pull
docker compose up -d --build

# 方式 2：仅重启（配置修改后）
docker compose down
docker compose up -d

# 方式 3：滚动更新（零停机）
docker compose up -d --no-deps --build myblog
```

### 数据库管理

```bash
# 进入 MySQL 容器
docker exec -it myblog-mysql mysql -u myblog -p

# 备份数据库
docker exec myblog-mysql mysqldump -u myblog -p'${MYSQL_PASSWORD}' blog > backup_$(date +%Y%m%d).sql

# 恢复数据库
docker exec -i myblog-mysql mysql -u myblog -p'${MYSQL_PASSWORD}' blog < backup_20260423.sql

# 查看数据库大小
docker exec myblog-mysql mysql -u myblog -p -e "SELECT table_schema AS 'Database', ROUND(SUM(data_length + index_length) / 1024 / 1024, 2) AS 'Size (MB)' FROM information_schema.tables WHERE table_schema = 'blog' GROUP BY table_schema;"
```

### 清理和维护

```bash
# 清理未使用的镜像
docker image prune -a

# 清理未使用的容器
docker container prune

# 清理未使用的卷（⚠️ 谨慎操作，会删除数据）
docker volume prune

# 查看磁盘使用情况
docker system df

# 查看容器资源使用
docker stats
```

### 监控和诊断

```bash
# 查看容器资源使用
docker stats myblog-app

# 进入容器内部
docker exec -it myblog-app sh

# 查看容器详细信息
docker inspect myblog-app

# 检查网络连接
docker network inspect myblog_myblog-network

# 查看健康检查状态
docker inspect --format='{{.State.Health.Status}}' myblog-app
```

---

## 🔍 故障排查

### 问题 1：容器启动失败

```bash
# 查看详细日志
docker compose logs myblog

# 常见原因：
# 1. 数据库未就绪 -> 等待 MySQL 健康检查通过
# 2. 端口冲突 -> 修改 docker-compose.yml 中的端口映射
# 3. 内存不足 -> 调整 JAVA_OPTS 或增加服务器内存
```

### 问题 2：无法连接数据库

```bash
# 检查 MySQL 是否运行
docker compose ps mysql

# 检查 MySQL 日志
docker compose logs mysql

# 测试数据库连接
docker exec -it myblog-app wget -qO- http://mysql:3306 || echo "Connection failed"

# 检查网络
docker network inspect myblog_myblog-network
```

### 问题 3：应用启动慢或 OOM

```bash
# 查看资源使用
docker stats myblog-app

# 调整 JVM 参数（在 docker-compose.yml 中）
environment:
  JAVA_OPTS: "-Xms512m -Xmx1g -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=512m"

# 调整容器资源限制
deploy:
  resources:
    limits:
      memory: 2G
```

### 问题 4：文件上传失败

```bash
# 检查 uploads 目录权限
ls -la /opt/myblog/uploads

# 修复权限
chown -R 1000:1000 /opt/myblog/uploads
chmod -R 755 /opt/myblog/uploads

# 检查磁盘空间
df -h
```

### 问题 5：Redis 连接失败

```bash
# 检查 Redis 状态
docker compose ps redis

# 检查 Redis 日志
docker compose logs redis

# 测试 Redis 连接
docker exec -it myblog-redis redis-cli ping
# 应返回：PONG
```

### 问题 6：健康检查失败

```bash
# 查看健康检查详情
docker inspect --format='{{json .State.Health}}' myblog-app | jq

# 手动测试健康端点
docker exec myblog-app wget -qO- http://localhost:8080/actuator/health

# 如果 Actuator 未启用，修改 Dockerfile 的健康检查：
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/ || exit 1
```

---

## 🔒 安全建议

### 1. 修改默认密码

**立即修改以下默认密码：**

```bash
# 在 .env 文件中
MYSQL_ROOT_PASSWORD=使用强密码（至少16位，包含大小写字母、数字、特殊字符）
MYSQL_PASSWORD=使用强密码
JWT_SECRET=使用随机生成的长字符串
```

生成强密码：
```bash
# Linux/Mac
openssl rand -base64 32

# 在线工具：https://passwordsgenerator.net/
```

### 2. 限制数据库访问

```yaml
# docker-compose.yml 中，注释掉或删除数据库的外部端口映射
# ports:
#   - "3306:3306"  # ❌ 不要暴露到公网
#   - "6379:6379"  # ❌ 不要暴露到公网
```

仅在需要外部访问时才临时开启：
```bash
# 临时开放（调试用）
docker compose up -d
# 完成后立即关闭
```

### 3. 使用 HTTPS

```bash
# 方案 1：使用 Nginx 反向代理（推荐）
# 安装 Nginx
sudo apt install nginx

# 配置 Nginx（/etc/nginx/sites-available/myblog）
server {
    listen 80;
    server_name your-domain.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com;
    
    ssl_certificate /etc/letsencrypt/live/your-domain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/your-domain.com/privkey.pem;
    
    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}

# 申请免费 SSL 证书
sudo apt install certbot python3-certbot-nginx
sudo certbot --nginx -d your-domain.com
```

### 4. 定期备份

```bash
#!/bin/bash
# backup.sh - 自动备份脚本

BACKUP_DIR="/opt/myblog/backups"
DATE=$(date +%Y%m%d_%H%M%S)
RETENTION_DAYS=7

mkdir -p $BACKUP_DIR

# 备份数据库
docker exec myblog-mysql mysqldump -u myblog -p'${MYSQL_PASSWORD}' blog > $BACKUP_DIR/db_$DATE.sql

# 备份上传文件
tar czf $BACKUP_DIR/uploads_$DATE.tar.gz -C /opt/myblog uploads

# 删除旧备份
find $BACKUP_DIR -type f -mtime +$RETENTION_DAYS -delete

echo "Backup completed: $DATE"
```

设置定时任务：
```bash
# 每天凌晨 2 点备份
crontab -e
0 2 * * * /opt/myblog/backup.sh >> /opt/myblog/backup.log 2>&1
```

### 5. 监控和告警

```bash
# 安装监控工具（可选）
# Portainer - Docker 可视化管理
docker run -d \
  -p 9000:9000 \
  --name portainer \
  --restart always \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -v portainer_data:/data \
  portainer/portainer-ce:latest

# 访问：http://your-server-ip:9000
```

### 6. 更新策略

```bash
# 定期检查安全更新
docker compose pull  # 拉取最新镜像
docker compose up -d  # 重新部署

# 订阅 Docker 安全公告
# https://docs.docker.com/security/
```

---

## 📊 性能优化建议

### 1. JVM 调优

根据服务器配置调整 `docker-compose.yml` 中的 `JAVA_OPTS`：

```yaml
# 2核2G 服务器
JAVA_OPTS: "-Xms256m -Xmx512m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=256m"

# 4核4G 服务器
JAVA_OPTS: "-Xms512m -Xmx1g -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=512m"

# 8核8G 服务器
JAVA_OPTS: "-Xms1g -Xmx2g -XX:MetaspaceSize=512m -XX:MaxMetaspaceSize=1g"
```

### 2. 数据库优化

```yaml
# docker-compose.yml 中 MySQL 配置
command:
  - --innodb-buffer-pool-size=256M  # 根据内存调整（建议为可用内存的 50-70%）
  - --max_connections=200
  - --query-cache-type=1
  - --query-cache-size=64M
```

### 3. Redis 优化

```yaml
# docker-compose.yml 中 Redis 配置
command: redis-server --appendonly yes --maxmemory 256mb --maxmemory-policy allkeys-lru
```

### 4. 日志轮转

已在 `application-prod.yaml` 中配置：
- 单文件最大：10MB
- 保留天数：30天
- 总大小上限：1GB

---

## 🎯 快速部署清单

```bash
# ✅ 1. 准备服务器（安装 Docker）
docker --version
docker compose version

# ✅ 2. 上传代码
cd /opt/myblog
git clone <your-repo> .

# ✅ 3. 配置环境变量
cp .env.example .env
vim .env  # 修改密码和 API Key

# ✅ 4. 启动服务
docker compose up -d

# ✅ 5. 等待健康检查（约 60-90 秒）
docker compose ps

# ✅ 6. 验证部署
curl http://localhost:8080/actuator/health

# ✅ 7. 配置防火墙
sudo ufw allow 8080/tcp

# ✅ 8. 设置自动备份
crontab -e
0 2 * * * /opt/myblog/backup.sh

# ✅ 完成！访问：http://your-server-ip:8080
```

---

## 📞 获取帮助

- 查看官方文档：[Docker Documentation](https://docs.docker.com/)
- 查看项目 Issues：[GitHub Issues](your-repo/issues)
- 查看应用日志：`docker compose logs -f myblog`

---

## 📝 更新记录

| 日期 | 版本 | 更新内容 |
|------|------|---------|
| 2026-04-23 | 1.0 | 初始版本，完整的 Docker 部署指南 |

---

**祝部署顺利！🎉**
