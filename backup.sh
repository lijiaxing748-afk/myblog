#!/bin/bash
# ============================================
# MyBlog 自动备份脚本
# 建议设置定时任务每天执行
# ============================================

set -e  # 遇到错误立即退出

# 配置变量
BACKUP_DIR="/opt/myblog/backups"
DATE=$(date +%Y%m%d_%H%M%S)
RETENTION_DAYS=7
LOG_FILE="/opt/myblog/backup.log"

# 创建备份目录
mkdir -p $BACKUP_DIR

# 日志函数
log() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $1" | tee -a $LOG_FILE
}

log "========== 开始备份 =========="

# 1. 备份数据库
log "正在备份数据库..."
if docker exec myblog-mysql mysqldump -u myblog -p'${MYSQL_PASSWORD}' blog > $BACKUP_DIR/db_$DATE.sql 2>>$LOG_FILE; then
    log "✓ 数据库备份成功: db_$DATE.sql"
    
    # 压缩备份文件
    gzip $BACKUP_DIR/db_$DATE.sql
    log "✓ 数据库备份已压缩: db_$DATE.sql.gz"
else
    log "✗ 数据库备份失败！"
    exit 1
fi

# 2. 备份上传文件
log "正在备份上传文件..."
if [ -d "/opt/myblog/uploads" ]; then
    tar czf $BACKUP_DIR/uploads_$DATE.tar.gz -C /opt/myblog uploads 2>>$LOG_FILE
    log "✓ 上传文件备份成功: uploads_$DATE.tar.gz"
else
    log "⚠ uploads 目录不存在，跳过备份"
fi

# 3. 备份配置文件（可选）
log "正在备份配置文件..."
if [ -f "/opt/myblog/.env" ]; then
    cp /opt/myblog/.env $BACKUP_DIR/env_$DATE.bak
    log "✓ 配置文件备份成功: env_$DATE.bak"
fi

# 4. 清理旧备份
log "清理 ${RETENTION_DAYS} 天前的旧备份..."
OLD_FILES=$(find $BACKUP_DIR -type f -mtime +$RETENTION_DAYS)
if [ -n "$OLD_FILES" ]; then
    find $BACKUP_DIR -type f -mtime +$RETENTION_DAYS -delete
    log "✓ 已删除旧备份文件"
else
    log "ℹ 没有需要清理的旧备份"
fi

# 5. 显示备份信息
log "========== 备份完成 =========="
log "备份目录: $BACKUP_DIR"
log "备份文件列表:"
ls -lh $BACKUP_DIR/*$DATE* 2>/dev/null | tee -a $LOG_FILE

# 6. 检查磁盘空间
DISK_USAGE=$(df -h $BACKUP_DIR | tail -1 | awk '{print $5}')
log "当前磁盘使用率: $DISK_USAGE"

# 警告：如果磁盘使用率超过 80%
USAGE_PERCENT=$(echo $DISK_USAGE | sed 's/%//')
if [ $USAGE_PERCENT -gt 80 ]; then
    log "⚠⚠⚠ 警告：磁盘使用率超过 80%，请清理空间！"
fi

log "=================================="

exit 0
