#!/bin/bash

BASE_DIR="/home/vigza/桌面/test/new"
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

stop_service() {
    local name=$1
    local pid_file="$BASE_DIR/pids/$name.pid"
    if [ -f "$pid_file" ]; then
        PID=$(cat "$pid_file")
        if kill -0 $PID 2>/dev/null; then
            kill $PID
            log_info "已停止 $name (PID: $PID)"
        else
            log_error "$name 进程不存在"
        fi
        rm "$pid_file"
    else
        log_error "$name PID文件不存在"
    fi
}

log_info "停止所有服务..."

stop_service "backend"
stop_service "frontend"

log_info "校园跑腿互助平台已停止"