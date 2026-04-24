#!/bin/bash
# ============================================
# MyBlog 一键部署脚本
# 适用于 Linux 服务器（Ubuntu/CentOS）
# ============================================

set -e

echo "=========================================="
echo "  MyBlog Docker 一键部署脚本"
echo "=========================================="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检查是否以 root 运行
if [ "$EUID" -ne 0 ]; then 
    echo -e "${RED}错误: 请使用 sudo 运行此脚本${NC}"
    exit 1
fi

# 1. 检查 Docker 是否安装
echo -e "${YELLOW}[1/6] 检查 Docker 安装...${NC}"
if ! command -v docker &> /dev/null; then
    echo -e "${YELLOW}Docker 未安装，正在安装...${NC}"
    curl -fsSL https://get.docker.com | sh
    systemctl start docker
    systemctl enable docker
    echo -e "${GREEN}✓ Docker 安装成功${NC}"
else
    echo -e "${GREEN}✓ Docker 已安装: $(docker --version)${NC}"
fi

# 2. 检查 Docker Compose 是否安装
echo -e "${YELLOW}[2/6] 检查 Docker Compose 安装...${NC}"
if ! command -v docker compose &> /dev/null; then
    echo -e "${YELLOW}Docker Compose 未安装，正在安装...${NC}"
    curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
    chmod +x /usr/local/bin/docker-compose
    ln -sf /usr/local/bin/docker-compose /usr/bin/docker-compose
    echo -e "${GREEN}✓ Docker Compose 安装成功${NC}"
else
    echo -e "${GREEN}✓ Docker Compose 已安装: $(docker compose version)${NC}"
fi

# 3. 检查配置文件
echo -e "${YELLOW}[3/6] 检查配置文件...${NC}"
if [ ! -f ".env" ]; then
    echo -e "${RED}✗ 未找到 .env 文件${NC}"
    if [ -f ".env.example" ]; then
        echo -e "${YELLOW}从 .env.example 创建 .env 文件...${NC}"
        cp .env.example .env
        echo -e "${RED}⚠️  请编辑 .env 文件并修改密码和 API Key！${NC}"
        echo -e "${YELLOW}执行: vim .env${NC}"
        read -p "按回车键继续..."
    else
        echo -e "${RED}✗ 也未找到 .env.example 文件${NC}"
        exit 1
    fi
else
    echo -e "${GREEN}✓ .env 文件存在${NC}"
fi

# 4. 创建必要的目录
echo -e "${YELLOW}[4/6] 创建必要的目录...${NC}"
mkdir -p uploads/avatar
mkdir -p uploads/covers
mkdir -p logs
mkdir -p backups
chmod -R 755 uploads logs backups
echo -e "${GREEN}✓ 目录创建成功${NC}"

# 5. 拉取最新代码（如果是 Git 仓库）
echo -e "${YELLOW}[5/6] 检查代码更新...${NC}"
if [ -d ".git" ]; then
    git pull || echo -e "${YELLOW}⚠ Git pull 失败，使用现有代码${NC}"
    echo -e "${GREEN}✓ 代码已是最新${NC}"
else
    echo -e "${YELLOW}⚠ 不是 Git 仓库，跳过更新${NC}"
fi

# 6. 启动服务
echo -e "${YELLOW}[6/6] 启动 Docker 服务...${NC}"
docker compose down 2>/dev/null || true
docker compose up -d --build

echo ""
echo -e "${GREEN}=========================================="
echo "  部署完成！"
echo "==========================================${NC}"
echo ""
echo -e "${YELLOW}等待服务启动（约 60-90 秒）...${NC}"
sleep 10

# 检查服务状态
echo ""
echo "服务状态："
docker compose ps

echo ""
echo -e "${YELLOW}查看日志: docker compose logs -f myblog${NC}"
echo -e "${YELLOW}健康检查: curl http://localhost:8080/actuator/health${NC}"
echo ""
echo -e "${GREEN}访问地址: http://your-server-ip:8080${NC}"
echo ""
echo -e "${RED}⚠️  重要提醒:${NC}"
echo "1. 如果尚未修改 .env 中的密码，请立即修改并重启服务"
echo "2. 配置防火墙: ufw allow 8080/tcp 或 firewall-cmd --add-port=8080/tcp"
echo "3. 设置自动备份: crontab -e 添加 '0 2 * * * /opt/myblog/backup.sh'"
echo ""
