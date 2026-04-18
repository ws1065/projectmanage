# Deployment Guide

## 1. 部署目标

适用于以下场景：

- 单机或小团队内部部署
- 前后端分离部署
- SQLite 作为轻量存储
- Nginx 作为静态资源与 API 反向代理入口

推荐部署拓扑：

```mermaid
flowchart TD
    Browser[Browser] --> Nginx[Nginx]
    Nginx --> Frontend[Frontend Dist]
    Nginx --> Backend[Spring Boot]
    Backend --> SQLite[(SQLite DB)]
```

## 2. 环境要求

- Linux x86_64
- JDK 17+
- Node.js 18+
- npm 9+
- 可选：`sqlite3`
- 可选：SMTP 服务
- 可选：钉钉机器人 webhook
- 可选：Docker 24+
- 可选：Docker Compose v2

## 3. 构建步骤

### 3.1 构建前端

```bash
cd frontend
npm install
npm run build
```

产物目录：

- `frontend/dist/`

### 3.2 构建后端

```bash
cd backend
export JAVA_HOME=/path/to/jdk17
export PATH=$JAVA_HOME/bin:$PATH
mvn clean package -DskipTests
```

Jar 位置：

- `backend/target/backend-0.0.1-SNAPSHOT.jar`

### 3.3 一键构建脚本

```bash
bash scripts/deploy/build-release.sh
```

## 4. 数据初始化

方式 1：使用脚本初始化

```bash
bash backend/scripts/init_db.sh
```

方式 2：直接启动后端，由 Spring Boot 自动执行 `schema.sql` 和 `data.sql`

默认数据库位置：

- `backend/data/projectman.db`

## 5. 后端部署

```bash
cd backend
export JAVA_HOME=/path/to/jdk17
export PATH=$JAVA_HOME/bin:$PATH
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

默认服务端口：

- `8080`

## 6. Docker / Compose 部署

### 6.1 直接启动应用

```bash
docker compose up -d --build
```

默认访问地址：

- 前端：`http://localhost:8088`
- 后端：`http://localhost:8080`

### 6.2 启动应用与监控

```bash
docker compose --profile monitoring up -d --build
```

监控地址：

- Prometheus：`http://localhost:9090`
- Alertmanager：`http://localhost:9093`

### 6.3 自动化部署脚本

```bash
bash scripts/deploy/deploy-compose.sh
bash scripts/deploy/deploy-compose.sh monitoring
```

## 7. Nginx 配置示例

```nginx
server {
    listen 80;
    server_name your-domain.example;

    root /opt/projectman/frontend/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

## 8. systemd 配置示例

```ini
[Unit]
Description=Projectman Backend
After=network.target

[Service]
WorkingDirectory=/opt/projectman/backend
Environment="JAVA_HOME=/opt/jdk-17"
Environment="PATH=/opt/jdk-17/bin:/usr/bin:/bin"
ExecStart=/opt/jdk-17/bin/java -jar /opt/projectman/backend/target/backend-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=5
User=www-data

[Install]
WantedBy=multi-user.target
```

## 9. 提醒通道配置

### 8.1 邮件

如果要启用真实邮件发送，需要补充标准 Spring Mail 配置，例如：

```yaml
spring:
  mail:
    host: smtp.example.com
    port: 465
    username: bot@example.com
    password: your-password
    properties:
      mail.smtp.auth: true
      mail.smtp.ssl.enable: true
```

### 8.2 钉钉

在 `application.yml` 或环境变量中提供 webhook：

```yaml
notification:
  channels:
    dingtalk:
      webhook: https://oapi.dingtalk.com/robot/send?access_token=...
```

### 8.3 定时分发开关

```yaml
notification:
  dispatch:
    enabled: true
    cron: "0 */30 * * * *"
```

说明：

- `enabled=false` 时只支持手动分发和预览，不做定时扫描

### 9.4 通道可用性验证

部署后可直接访问：

```bash
curl http://127.0.0.1:8080/api/notifications/channels/status
curl "http://127.0.0.1:8080/api/notifications/channels/verify?channel=EMAIL"
curl "http://127.0.0.1:8080/api/notifications/channels/verify?channel=DINGTALK"
```

## 10. 升级与回滚建议

升级前建议：

1. 备份 `backend/data/projectman.db`
2. 备份当前后端 Jar
3. 备份前端 `dist/`

回滚方式：

1. 停止后端服务
2. 恢复旧版 Jar
3. 恢复旧版 SQLite 数据文件
4. 恢复旧版 `dist/`

## 11. 部署检查清单

- 前端 `dist/` 已构建
- 后端 Jar 已构建
- JDK 版本为 17+
- `projectman.db` 已初始化
- Nginx 反向代理已配置
- `/api/session/me` 可访问
- `/api/reports/burndown` 可访问
- `/actuator/health` 可访问
- `/actuator/prometheus` 可访问
- 如需提醒外发，SMTP / webhook 已配置
- 如使用 Docker Compose，`docker compose ps` 显示服务健康
