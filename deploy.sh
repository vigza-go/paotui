#!/bin/bash
# Campus Runner 一键构建部署脚本

set -e

echo "=========================================="
echo "  校园跑腿互助平台 - Docker 部署脚本"
echo "=========================================="

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# 检查 Docker
if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误: Docker 未安装${NC}"
    exit 1
fi

if ! command -v docker compose &> /dev/null && ! command -v docker-compose &> /dev/null; then
    echo -e "${RED}错误: Docker Compose 未安装${NC}"
    exit 1
fi

DOCKER_COMPOSE=$(command -v docker compose &> /dev/null && echo "docker compose" || echo "docker-compose")

# 解析参数
ACTION=${1:-build}

case $ACTION in
  build)
    echo -e "${GREEN}==> 构建镜像 (包含 npm build + mvn package)${NC}"
    echo -e "${YELLOW}注意: 首次构建需要下载大量依赖，请耐心等待...${NC}"

    # 复制环境变量文件
    if [ ! -f .env ]; then
        cp .env.example .env
        echo -e "${YELLOW}已创建 .env 文件，请根据需要修改${NC}"
    fi

    # 构建
    $DOCKER_COMPOSE build --no-cache
    echo -e "${GREEN}构建完成！${NC}"
    ;;

  up)
    echo -e "${GREEN}==> 启动所有服务${NC}"

    # 复制环境变量文件
    if [ ! -f .env ]; then
        cp .env.example .env
    fi

    $DOCKER_COMPOSE up -d

    echo ""
    echo -e "${GREEN}=========================================="
    echo -e "  服务启动成功！"
    echo -e "==========================================${NC}"
    echo -e "  前端页面:  http://localhost"
    echo -e "  用户端API: http://localhost:8080"
    echo -e "  管理后台:  http://localhost/admin"
    echo -e "  Swagger:   http://localhost:8080/doc.html"
    echo -e "  Redis:     localhost:6379"
    echo -e "  MySQL:     localhost:3306"
    echo ""
    echo -e "  管理后台账号: admin / 123456"
    echo -e "  测试用户:     13800138000 / 123456"
    echo ""
    echo -e "${YELLOW}查看日志: ${DOCKER_COMPOSE} logs -f${NC}"
    echo -e "${YELLOW}停止服务: ${DOCKER_COMPOSE} down${NC}"
    ;;

  down)
    echo -e "${GREEN}==> 停止所有服务${NC}"
    $DOCKER_COMPOSE down
    echo -e "${GREEN}服务已停止${NC}"
    ;;

  restart)
    echo -e "${GREEN}==> 重启所有服务${NC}"
    $DOCKER_COMPOSE restart
    echo -e "${GREEN}重启完成${NC}"
    ;;

  logs)
    $DOCKER_COMPOSE logs -f ${2:-}
    ;;

  clean)
    echo -e "${RED}==> 清理所有数据（慎用！）${NC}"
    read -p "确定要删除所有容器和数据卷吗？(y/N): " confirm
    if [ "$confirm" = "y" ]; then
        $DOCKER_COMPOSE down -v
        echo -e "${GREEN}已清理${NC}"
    fi
    ;;

  *)
    echo "用法: $0 {build|up|down|restart|logs|clean}"
    echo ""
    echo "  build   - 构建 Docker 镜像（首次或更新代码后）"
    echo "  up      - 启动所有服务"
    echo "  down    - 停止所有服务"
    echo "  restart - 重启所有服务"
    echo "  logs    - 查看日志（可选: logs [服务名]）"
    echo "  clean   - 清理所有容器和数据卷"
    exit 1
    ;;
esac
