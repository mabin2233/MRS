#!/bin/bash
# =============================================
# MRS 宠物店管理系统 - 阿里云 ECS 一键初始化
# 适用: Alibaba Cloud Linux 3 / CentOS 8+
# =============================================
set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  MRS 宠物店管理系统 - ECS 初始化脚本${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""

# ---- 检查 root ----
if [ "$(id -u)" != "0" ]; then
   echo "请使用 root 用户执行此脚本"
   exit 1
fi

# ---- 1. 系统更新 ----
echo -e "${YELLOW}[1/6] 更新系统软件包...${NC}"
dnf update -y -q 2>/dev/null || yum update -y -q

# ---- 2. 设置时区 ----
echo -e "${YELLOW}[2/6] 设置时区为上海...${NC}"
timedatectl set-timezone Asia/Shanghai

# ---- 3. 安装 Docker ----
echo -e "${YELLOW}[3/6] 安装 Docker...${NC}"
if ! command -v docker &>/dev/null; then
    curl -fsSL https://get.docker.com | bash -s docker
    systemctl enable docker
    systemctl start docker

    # 阿里云镜像加速 + 日志限制
    mkdir -p /etc/docker
    cat > /etc/docker/daemon.json << 'EOF'
{
  "registry-mirrors": ["https://registry.cn-hangzhou.aliyuncs.com"],
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  }
}
EOF
    systemctl restart docker
    echo -e "${GREEN}Docker 安装完成${NC}"
else
    echo "Docker 已安装，跳过"
fi

# ---- 4. 安装 Docker Compose ----
echo -e "${YELLOW}[4/6] 安装 Docker Compose...${NC}"
if ! command -v docker-compose &>/dev/null; then
    curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" \
        -o /usr/local/bin/docker-compose
    chmod +x /usr/local/bin/docker-compose
    echo -e "${GREEN}Docker Compose 安装完成: $(docker-compose --version)${NC}"
else
    echo "Docker Compose 已安装: $(docker-compose --version)"
fi

# ---- 5. 安装 Nginx ----
echo -e "${YELLOW}[5/6] 安装 Nginx...${NC}"
if ! command -v nginx &>/dev/null; then
    dnf install -y nginx -q 2>/dev/null || yum install -y nginx -q
    systemctl enable nginx
    echo -e "${GREEN}Nginx 安装完成${NC}"
else
    echo "Nginx 已安装，跳过"
fi

# ---- 6. 创建目录和备份脚本 ----
echo -e "${YELLOW}[6/6] 创建项目目录和备份脚本...${NC}"
mkdir -p /opt/mrs /opt/backup

# 数据库自动备份脚本（Docker MySQL 方案用）
cat > /opt/backup/backup.sh << 'BACKUP'
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR=/opt/backup
RETENTION_DAYS=30

mkdir -p "$BACKUP_DIR"

# 备份
docker exec mrs-mysql mysqldump -uroot -proot123 mrs_db 2>/dev/null | gzip > "$BACKUP_DIR/mrs_${DATE}.sql.gz"

# 清理过期备份
find "$BACKUP_DIR" -name "mrs_*.sql.gz" -mtime +$RETENTION_DAYS -delete 2>/dev/null

echo "[$DATE] Backup completed: mrs_${DATE}.sql.gz" >> "$BACKUP_DIR/backup.log"
BACKUP
chmod +x /opt/backup/backup.sh

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  ECS 初始化完成!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo "环境信息:"
echo "  Docker:        $(docker --version)"
echo "  Docker Compose: $(docker-compose --version)"
echo "  Nginx:         $(nginx -v 2>&1)"
echo ""
echo "----------------------------------------"
echo "下一步操作:"
echo "----------------------------------------"
echo ""
echo "1. 上传项目文件到 /opt/mrs/"
echo "   scp -r ./* root@$(curl -s ifconfig.me):/opt/mrs/"
echo ""
echo "2. 启动服务"
echo "   cd /opt/mrs"
echo "   docker compose up -d --build"
echo ""
echo "3. 访问应用"
echo "   http://$(curl -s ifconfig.me):8080"
echo "   默认账号: 13800000000"
echo "   默认密码: admin123"
echo ""
echo "4. （可选）配置 Nginx 反向代理"
echo "   详见 docs/阿里云部署指南.md"
echo ""
