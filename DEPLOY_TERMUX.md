# Termux + frp 内网穿透部署记录

## 部署日期
2026-05-19

## 环境背景

由于 vigza.top 服务器内存极小（1.6GB），之前在该服务器上部署时出现内存不足的问题（npm build 导致 OOM）。

改用用户自己的 Android 手机（Termux）作为部署环境，通过 frp 内网穿透暴露服务。

## 网络拓扑

```
用户手机 (Termux)                      frps 服务器              互联网
┌─────────────────────┐              ┌─────────────────┐      ┌──────────────┐
│  runner-api  :8082  │──────────>│   frps :7000    │      │             │
│  runner-admin:8081  │            │                 │      │  pweb1.vigza.top
│  nginx       :8080  │──────────>│   :8000 (http)  │<─────│  (域名)
│  MariaDB     :3306  │            │                 │      │             │
│  Redis       :6379  │            └─────────────────┘      └──────────────┘
│  Python      :3000  │
└─────────────────────┘
```

## 部署步骤

### 1. Termux 环境准备

需要安装的软件包：
```bash
pkg install -y openjdk-17-x    # Java 17 JRE
pkg install -y nodejs         # Node.js
pkg install -y mariadb         # MariaDB
pkg install -y redis          # Redis
pkg install -y python          # Python (用于 http.server)
pkg install -y nginx           # Nginx
```

### 2. 服务启动

#### MariaDB
```bash
mkdir -p /data/data/com.termux/files/usr/var/run/mysqld
chmod 777 /data/data/com.termux/files/usr/var/run/mysqld
mariadbd-safe &
```

#### Redis
```bash
redis-server --daemonize yes
```

#### 创建数据库
```bash
mysql -u root -e "CREATE DATABASE IF NOT EXISTS campus_runner CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root campus_runner < schema.sql
```

#### runner-api (端口 8082)
```bash
export JAVA_HOME=/data/data/com.termux/files/usr/lib/jvm/java-17-openjdk
nohup java -Xms64m -Xmx192m -XX:+UseG1GC -Dfile.encoding=UTF-8 \
  -jar runner-api-1.0.0.jar \
  --server.port=8082 \
  --spring.profiles.active=mysql \
  --spring.datasource.url="jdbc:mysql://localhost:3306/campus_runner?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true" \
  --spring.datasource.username=root \
  --spring.datasource.password= \
  --spring.data.redis.host=localhost \
  --spring.data.redis.port=6379 \
  > api.log 2>&1 &
```

#### runner-admin (端口 8081)
```bash
export JAVA_HOME=/data/data/com.termux/files/usr/lib/jvm/java-17-openjdk
nohup java -Xms64m -Xmx128m -XX:+UseG1GC -Dfile.encoding=UTF-8 \
  -jar runner-admin-1.0.0.jar \
  --server.port=8081 \
  --spring.profiles.active=mysql \
  --spring.datasource.url="jdbc:mysql://localhost:3306/campus_runner?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true" \
  --spring.datasource.username=root \
  --spring.datasource.password= \
  --spring.data.redis.host=localhost \
  --spring.data.redis.port=6379 \
  > admin.log 2>&1 &
```

### 3. 前端部署

使用 nginx 托管静态文件并反向代理 API：

```bash
# nginx 配置 /data/data/com.termux/files/usr/etc/nginx/nginx.conf
worker_processes 1;
events {
    worker_connections 1024;
}
http {
    include /data/data/com.termux/files/usr/etc/nginx/mime.types;
    default_type application/octet-stream;
    
    server {
        listen 8080;
        server_name _;
        
        root /data/data/com.termux/files/home/dist;
        index index.html;
        
        location / {
            try_files $uri $uri/ /index.html;
        }
        
        location /api/ {
            proxy_pass http://127.0.0.1:8082;
            proxy_http_version 1.1;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        }
        
        location /admin/ {
            proxy_pass http://127.0.0.1:8081;
            proxy_http_version 1.1;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        }
        
        location /ws-raw {
            proxy_pass http://127.0.0.1:8082;
            proxy_http_version 1.1;
            proxy_set_header Upgrade $http_upgrade;
            proxy_set_header Connection "upgrade";
        }
    }
}
```

启动 nginx：
```bash
nginx -c /data/data/com.termux/files/usr/etc/nginx/nginx.conf &
```

### 4. frp 内网穿透配置

frpc.toml:
```toml
serverAddr = "47.102.45.126"
serverPort = 7000
auth.token = "Aa1887415157"

[[proxies]]
name = "web-a"
type = "http"
localPort = 8080
customDomains = ["pweb1.vigza.top"]

[[proxies]]
name = "test-tcp"
type = "tcp"
localIP = "127.0.0.1"
localPort = 8022
remotePort = 6000
```

启动 frpc：
```bash
cd /data/data/com.termux/files/home/frp/frp_0.61.1_linux_arm64
./frpc -c frpc.toml
```

### 5. frps 服务器配置 (47.102.45.126)

在 frps 服务器上添加 nginx 配置：
```nginx
server {
    listen 80;
    server_name pweb1.vigza.top;
    
    location / {
        proxy_pass http://127.0.0.1:8000;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

frps.toml:
```toml
bindPort = 7000
auth.token = "Aa1887415157"
vhostHTTPPort = 8000
```

**重要**: frp 0.61.x 不支持 `bindTCPPort` 配置项！TCP 端口由 frpc 通过控制连接注册，frps 自动在 frpc 指定的 remotePort 上创建监听。

### 6. 数据库用户初始化

使用 Python 生成 BCrypt 密码哈希：
```python
import bcrypt
hash = bcrypt.hashpw(b'123456', bcrypt.gensalt()).decode()
# 将 hash 通过 base64 或文件传输到 Termux，避免 shell 转义问题
```

更新密码（注意 $ 符号需要转义）：
```bash
mysql -u root campus_runner -e "UPDATE sys_user SET password='\$2b\$12\$...' WHERE phone='13800138000';"
mysql -u root campus_runner -e "UPDATE sys_admin SET password='\$2b\$12\$...' WHERE username='admin';"
```

## 遇到的问题及解决

### 1. shell 转义破坏密码哈希
- 问题：密码哈希中的 `$` 被 shell 解释
- 解决：使用 base64 编码传输或 `$` 转义

### 2. 前端 dist 太旧
- 问题：旧的 dist 文件（5月7日）缺少 loginType 修复
- 解决：本地重新构建并上传

### 3. 端口冲突
- 问题：nginx 和 runner-api 都想用 8080
- 解决：runner-api 改用 8082，nginx 用 8080

### 4. MariaDB 驱动缺失
- 问题：JAR 包中没有 MariaDB 驱动
- 解决：使用 MySQL profile（MySQL 驱动兼容 MariaDB 协议）

### 5. frp 0.61.x bindTCPPort 不支持
- 问题：frps 配置使用 `bindTCPPort = 6000` 导致 "json: unknown field" 错误
- 根因：frp 0.61.x 使用新的配置格式，TCP 端口由 frpc 动态注册
- 解决：删除 frps.toml 中的 `bindTCPPort`，由 frpc 的 `remotePort` 自动创建监听

### 6. SSH 隧道断开
- 问题：直接连接 192.168.22.84:8022 超时，或通过 vigza.top:6000 SSH 返回 "Connection closed"
- 可能原因：Termux SSH 服务未运行、手机进入省电模式、IP地址变化
- 解决：确保 Termux 在前台运行，SSH 服务已启动 (`sshd`)

## 访问地址

| 服务 | 地址 |
|------|------|
| 前端页面 | http://pweb1.vigza.top |
| 用户端API | http://pweb1.vigza.top/api |
| 管理后台API | http://pweb1.vigza.top/admin |

## 测试账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 用户端 | 13800138000 | 123456 |
| 管理后台 | admin | 123456 |

## 内存优化

Termux 环境内存有限（~5.7GB），JVM 参数需要限制：
- runner-api: `-Xms64m -Xmx192m`
- runner-admin: `-Xms64m -Xmx128m`

## 文件传输

由于 SSH 连接不稳定，使用 SFTP 分段上传：
```bash
sftp -P 8022 u0_a69@192.168.22.84
put runner-api-1.0.0.jar
put runner-admin-1.0.0.jar
```

大文件先压缩再上传：
```bash
tar -czf dist.tar.gz dist/
```
