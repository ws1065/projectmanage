# Projectman

研发团队工时填报与效能汇总系统。

这是一套围绕“产品迭代需求 + 技术研究需求”设计的研发效能系统，目标是替代传统日填报，改用任务拆分、开始/完成流转、延期原因、提醒机制和观测看板来形成完整闭环。

## 1. 系统定位

适用场景：

- 研发团队不希望做繁琐的每日工时填报
- 希望按需求、功能点、测试点、缺陷修复点统一管理工时
- 希望同时看到项目交付视角和团队负载视角
- 需要支持产品迭代类需求和技术研究类需求

核心原则：

- 任务必须拆分到小粒度
- 通过“开始任务 / 完成任务”驱动工时流转
- 逾期任务必须填写延期原因
- 所有关键动作进入生命周期时间轴
- 看板统计和提醒逻辑共用一套任务口径

## 2. 当前能力总览

当前仓库已实现：

- Spring Boot 3.x + MyBatis-Plus + SQLite 后端
- React + Ant Design + ECharts 前端
- 产品迭代 / 技术研究双类型统一建模
- 燃尽图、生命周期、团队负载看板
- 团队 / 项目 / 迭代 / 需求摘要管理视图
- 提醒配置、提醒命中预览、提醒分发执行
- Excel / Git 导入、禅道适配接口预留、导入批次历史
- 基础权限边界与可编辑管理页
- 审计日志高级筛选与 CSV / Excel 双格式导出
- Docker / Compose 部署脚本
- Actuator / Prometheus 监控暴露与告警规则示例

## 3. 系统架构图

```mermaid
flowchart LR
    UI[React Frontend] --> API[Spring Boot REST API]
    API --> DB[(SQLite)]
    API --> Notify[Notification Service]
    API --> Import[Import Adapters]
    Notify --> Email[Email Sender]
    Notify --> DingTalk[DingTalk Sender]
    Import --> Excel[Excel Adapter]
    Import --> Git[Git Adapter]
    Import --> Zentao[Zentao Adapter Placeholder]
```

## 4. 两类需求流程

### 4.1 产品迭代需求

```mermaid
flowchart TD
    A[需求创建] --> B[架构设计/评审]
    B --> C[产品设计/评审]
    C --> D[UI设计/评审]
    D --> E[任务拆分与估时]
    E --> F[开发执行]
    F --> G[测试点评估]
    G --> H[测试执行]
    H --> I[缺陷修复]
    I --> J[需求验收]
    J --> K[发布]
```

特点：

- 多角色协同
- 所有角色都可以估时
- 缺陷修复纳入燃尽和工时统计
- 超期未完成必须写延期原因

### 4.2 技术研究需求

```mermaid
flowchart TD
    A[研究需求创建] --> B[拆分研究任务]
    B --> C[预估工时]
    C --> D[开始研究]
    D --> E[完成研究]
    E --> F[输出结论]
```

特点：

- 默认单人负责
- 同样进入统一燃尽与团队负载统计
- 也受延期说明和提醒规则约束

## 5. 功能模块说明

### 5.1 交付观测台

包含：

- 迭代 / 研究周期燃尽图
- 生命周期时间轴
- 团队负载热力图
- 当前推进建议

适合：

- 项目经理、技术负责人、交付负责人查看全局状态

### 5.2 基础管理工作区

包含：

- 团队概览
- 项目与迭代概览
- 需求摘要列表
- 基于角色权限的新增 / 编辑入口

适合：

- 产品经理、负责人、管理员进行基础对象维护

### 5.3 提醒配置中心

包含：

- 提醒规则配置
- 到期 / 逾期提醒命中预览
- 提醒分发执行

支持：

- `EMAIL`
- `DINGTALK`
- 无真实外发能力时自动降级到日志 sender

### 5.4 导入中心

包含：

- 导入适配器列表
- 模板下载
- 导入预览
- 执行导入
- 最近导入批次历史

当前导入源：

- `EXCEL`
- `GIT`
- `ZENTAO` 接口预留

## 6. 主要页面结构

| 工作区 | 主要内容 | 当前状态 |
|---|---|---|
| 交付观测台 | 燃尽图、生命周期、团队负载 | 已实现 |
| 基础管理 | 团队 / 项目 / 迭代 / 需求管理 | 已实现 |
| 提醒配置 | 规则配置、提醒预览、提醒分发 | 已实现 |
| 导入中心 | 模板下载、预览、执行、批次历史 | 已实现 |

## 7. 仓库结构

```text
projectman/
├─ backend/
│  ├─ src/main/java/com/projectman/backend/
│  │  ├─ management/
│  │  ├─ notification/
│  │  ├─ importer/
│  │  ├─ report/
│  │  ├─ requirement/
│  │  ├─ project/
│  │  ├─ team/
│  │  ├─ task/
│  │  └─ session/
│  ├─ src/main/resources/db/
│  │  ├─ schema.sql
│  │  └─ data.sql
│  ├─ scripts/
│  │  └─ init_db.sh
│  ├─ Dockerfile
│  └─ pom.xml
├─ frontend/
│  ├─ src/
│  │  ├─ components/
│  │  ├─ services/
│  │  ├─ types/
│  │  └─ lib/
│  ├─ Dockerfile
│  ├─ nginx.conf
│  ├─ package.json
│  └─ vite.config.ts
├─ docker-compose.yml
├─ scripts/
│  ├─ deploy/
│  └─ ops/
├─ ops/
│  ├─ prometheus/
│  └─ alertmanager/
├─ docs/
│  └─ api.md
└─ README.md
```

## 8. 环境要求

- JDK 17+
- Node.js 18+
- npm 9+
- 可选：`sqlite3`

说明：

- 后端基于 Spring Boot 3.x，必须使用 JDK 17+
- 如果本机没有 `sqlite3`，后端首次启动时也会自动初始化数据库

## 9. 本地开发启动

### 9.1 初始化数据库

如果本机已经安装 `sqlite3`：

```bash
bash backend/scripts/init_db.sh
```

脚本位置：

- [backend/scripts/init_db.sh](/home/wsw/workspace/projectman/backend/scripts/init_db.sh)

### 9.2 启动后端

```bash
cd backend
export JAVA_HOME=/path/to/jdk17
export PATH=$JAVA_HOME/bin:$PATH
mvn spring-boot:run
```

默认地址：

- `http://localhost:8080`

### 9.3 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认地址：

- `http://localhost:5173`

说明：

- Vite 已代理 `/api` 到 `http://localhost:8080`

## 10. Docker / Compose 启动

### 10.1 启动应用

```bash
docker compose up -d --build
```

默认地址：

- 前端：`http://localhost:8088`
- 后端：`http://localhost:8080`

### 10.2 启动应用 + 监控

```bash
docker compose --profile monitoring up -d --build
```

额外地址：

- Prometheus：`http://localhost:9090`
- Alertmanager：`http://localhost:9093`

### 10.3 现成部署脚本

```bash
bash scripts/deploy/build-release.sh
bash scripts/deploy/deploy-compose.sh
bash scripts/deploy/deploy-compose.sh monitoring
```

## 11. 测试与构建

### 11.1 后端测试

```bash
cd backend
export JAVA_HOME=/path/to/jdk17
export PATH=$JAVA_HOME/bin:$PATH
mvn test
```

### 11.2 前端测试

```bash
cd frontend
npm test
```

### 11.3 前端构建

```bash
cd frontend
npm run build
```

## 12. API 概览

详细接口见：

- [docs/api.md](/home/wsw/workspace/projectman/docs/api.md)

关键接口分类：

- 报表：`/api/reports/*`
- 需求：`/api/requirements/*`
- 任务：`/api/tasks/*`
- 团队：`/api/teams/*`
- 项目 / 周期：`/api/projects/*`
- 提醒：`/api/notifications/*`
- 导入：`/api/imports/*`
- 会话 / 权限：`/api/session/*`

## 13. 导入使用方法

### 12.1 Excel 导入

步骤：

1. 进入“导入中心”
2. 选择 `Excel 批量导入`
3. 点击“下载模板”
4. 按模板填入项目、周期、需求、任务、责任人等字段
5. 上传文件后先做“预览”
6. 预览无误后执行导入

### 12.2 Git 导入

步骤：

1. 选择 `Git 结构化导入`
2. 下载 JSON 模板
3. 按字段结构生成 JSON
4. 上传、预览、执行导入

### 12.3 禅道导入

当前状态：

- 已保留适配接口
- 已提供模板骨架
- 尚未绑定具体禅道版本表结构

## 14. 提醒功能说明

### 13.1 提醒规则

支持配置：

- 渠道：邮件 / 钉钉
- 提醒级别：责任人、责任人加负责人等
- 提前量：分钟 / 小时 / 天
- 范围：全部 / 项目 / 迭代 / 需求
- 对象：Task / Requirement

### 13.2 提醒预览

系统会根据：

- 当前时间
- 任务计划结束时间
- 提醒提前量

计算：

- 即将到期提醒
- 已逾期提醒

### 13.3 提醒分发

说明：

- 若已配置 SMTP，可走邮件外发
- 若已配置钉钉机器人 webhook，可走钉钉外发
- 若未配置真实通道，会自动降级到日志输出，不会导致系统报错

### 14.4 提醒通道生产校验

页面已支持：

- `EMAIL` 通道状态查看
- `DINGTALK` 通道状态查看
- 通道配置验证按钮

后端接口：

- `GET /api/notifications/channels/status`
- `GET /api/notifications/channels/verify?channel=EMAIL`
- `GET /api/notifications/channels/verify?channel=DINGTALK`

## 15. 推荐部署方式

当前仓库最适合的部署方式是：

- 前端构建成静态资源
- 后端以 Spring Boot Jar 方式运行
- SQLite 作为单机数据库
- Nginx 做静态资源和 `/api` 反向代理

部署拓扑：

```mermaid
flowchart TD
    Browser[Browser] --> Nginx[Nginx]
    Nginx --> Frontend[Frontend Dist]
    Nginx --> Backend[Spring Boot Jar]
    Backend --> SQLite[(SQLite DB)]
```

### 15.1 前端部署

```bash
cd frontend
npm install
npm run build
```

构建产物：

- `frontend/dist/`

### 15.2 后端部署

```bash
cd backend
export JAVA_HOME=/path/to/jdk17
export PATH=$JAVA_HOME/bin:$PATH
mvn clean package -DskipTests
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

### 15.3 Nginx 反向代理示例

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

### 15.4 systemd 运行后端示例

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

## 16. 运维与监控

常用巡检脚本：

```bash
bash scripts/ops/check-health.sh
bash scripts/ops/check-alerting.sh
```

关键端点：

- `GET /actuator/health`
- `GET /actuator/metrics`
- `GET /actuator/prometheus`

仓库已包含：

- `ops/prometheus/prometheus.yml`
- `ops/prometheus/alerts/projectman-rules.yml`
- `ops/alertmanager/alertmanager.yml`

## 17. SQLite 与数据文件说明

默认数据库位置：

- `backend/data/projectman.db`

建议：

- 把 `backend/data/` 目录做定期备份
- 不要把生产 SQLite 文件直接提交到仓库
- 升级前先备份 `.db` 文件

## 18. 页面截图

真实页面截图目录：

- [docs/screenshots](/home/wsw/workspace/projectman/docs/screenshots)

建议优先查看：

- `dashboard-overview.png`
- `management-workspace.png`
- `task-workspace.png`
- `requirement-hub.png`
- `notification-settings.png`
- `import-center.png`
- `audit-export.png`

## 19. 当前实现边界

当前已经实现：

- 统一数据模型
- 看板、提醒、导入、基础管理
- 可编辑管理页和基础权限边界

当前仍建议后续继续补强：

- 任务拆分工作区的进一步增强
- 更细粒度权限模型
- 邮件 / 钉钉真实生产配置
- 更完整的批量导入错误导出与审计
- Docker / Compose 部署脚本

## 20. 功能演进建议

建议按以下顺序继续推进：

1. 完善任务拆分与任务维护工作区
2. 把需求详情页和任务工作区做强联动
3. 引入更细粒度权限与角色菜单控制
4. 增加生产部署脚本与运维监控
5. 补导出报表和审计日志能力

## 21. 文档索引

- API 文档：[docs/api.md](/home/wsw/workspace/projectman/docs/api.md)
- 部署文档：[docs/deployment.md](/home/wsw/workspace/projectman/docs/deployment.md)
- 运维文档：[docs/operations.md](/home/wsw/workspace/projectman/docs/operations.md)
- 导入指南：[docs/import-guide.md](/home/wsw/workspace/projectman/docs/import-guide.md)
- 截图占位说明：[docs/screenshots/README.md](/home/wsw/workspace/projectman/docs/screenshots/README.md)
- 数据初始化脚本：[backend/scripts/init_db.sh](/home/wsw/workspace/projectman/backend/scripts/init_db.sh)
- 数据库 Schema：[backend/src/main/resources/db/schema.sql](/home/wsw/workspace/projectman/backend/src/main/resources/db/schema.sql)
- 演示数据：[backend/src/main/resources/db/data.sql](/home/wsw/workspace/projectman/backend/src/main/resources/db/data.sql)
