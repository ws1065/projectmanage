# Projectman

研发团队工时填报与效能汇总系统。

当前仓库已具备：

- Spring Boot 3.x + MyBatis-Plus + SQLite 后端
- React + Ant Design + ECharts 前端
- 燃尽图、生命周期、团队负载看板
- 提醒配置、提醒预览与提醒分发接口
- Excel / Git 导入、禅道适配接口预留、导入批次历史

## 环境要求

- JDK 17+
- Node.js 18+
- npm 9+

## 启动方式

### 1. 初始化数据库

如果本机已安装 `sqlite3`：

```bash
bash backend/scripts/init_db.sh
```

如果未安装 `sqlite3`，也可以直接启动后端，Spring Boot 会自动执行 `schema.sql` 和 `data.sql` 初始化。

### 2. 启动后端

```bash
cd backend
export JAVA_HOME=/path/to/jdk17
export PATH=$JAVA_HOME/bin:$PATH
mvn spring-boot:run
```

默认地址：

- `http://localhost:8080`

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认地址：

- `http://localhost:5173`

Vite 已代理 `/api` 到 `http://localhost:8080`。

## 测试

后端：

```bash
cd backend
export JAVA_HOME=/path/to/jdk17
export PATH=$JAVA_HOME/bin:$PATH
mvn test
```

前端：

```bash
cd frontend
npm test
npm run build
```

## 主要入口

- 交付观测台：燃尽图、生命周期、团队负载
- 提醒配置：提醒规则管理、提醒命中预览、提醒分发
- 导入中心：模板下载、预览、执行导入、批次历史

## 文档

- API 说明见 [docs/api.md](/home/wsw/workspace/projectman/docs/api.md)
