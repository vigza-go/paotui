#!/bin/bash

BASE_DIR="/home/vigza/桌面/test/new"
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

check_mysql() {
    if docker exec gapasea-mysql mysql -uroot -proot -e "USE campus_runner;" 2>/dev/null; then
        log_info "MySQL 连接成功"
        return 0
    else
        log_error "MySQL 连接失败"
        return 1
    fi
}

check_redis() {
    if docker exec campus-runner-redis redis-cli ping 2>/dev/null | grep -q PONG; then
        log_info "Redis 连接成功"
        return 0
    else
        log_error "Redis 连接失败"
        return 1
    fi
}

start_redis() {
    log_info "启动 Redis..."
    cd "$BASE_DIR"
    docker compose up -d redis
    sleep 3
}

start_backend() {
    log_info "启动后端服务..."
    cd "$BASE_DIR/campus-runner-backend/runner-api"
    nohup java -jar target/runner-api-1.0.0.jar > "$BASE_DIR/logs/backend.log" 2>&1 &
    BACKEND_PID=$!
    echo $BACKEND_PID > "$BASE_DIR/pids/backend.pid"
    log_info "后端服务已启动 (PID: $BACKEND_PID)"
}

start_frontend() {
    log_info "启动前端服务..."
    cd "$BASE_DIR/campus-runner-web"
    nohup npm run dev > "$BASE_DIR/logs/frontend.log" 2>&1 &
    FRONTEND_PID=$!
    echo $FRONTEND_PID > "$BASE_DIR/pids/frontend.pid"
    log_info "前端服务已启动 (PID: $FRONTEND_PID)"
}

mkdir -p "$BASE_DIR/logs" "$BASE_DIR/pids"

log_info "==================== 启动服务 ===================="

log_info "检查 MySQL..."
if docker ps --format "{{.Names}}" | grep -q "^gapasea-mysql$"; then
    log_info "使用现有 gapasea-mysql"
    check_mysql
else
    log_error "gapasea-mysql 未运行"
fi

start_redis
check_redis

if [ -f "$BASE_DIR/campus-runner-backend/runner-api/target/runner-api-1.0.0.jar" ]; then
    start_backend
else
    log_warn "后端jar包不存在，跳过后端启动"
    log_info "请先构建后端: cd $BASE_DIR/campus-runner-backend && mvn clean package -DskipTests"
fi

if [ -d "$BASE_DIR/campus-runner-web/node_modules" ]; then
    start_frontend
else
    log_warn "前端依赖未安装，跳過前端启动"
    log_info "请先安装前端依赖: cd $BASE_DIR/campus-runner-web && npm install"
fi

sleep 2

log_info "========================================="
log_info "校园跑腿互助平台已启动"
log_info "后端API: http://localhost:8080"
log_info "前端页面: http://localhost:5173"
log_info "========================================="