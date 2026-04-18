# Operations Guide

## 1. 运维关注点

系统当前以 SQLite 为核心存储，适合轻量团队部署。运维重点集中在：

- 数据库文件备份
- 后端进程可用性
- 提醒通道配置
- 导入批次失败排查
- Prometheus 指标采集与告警规则检查

## 2. SQLite 文件维护

默认路径：

- `backend/data/projectman.db`

建议：

- 每天做一次快照备份
- 升级前必须备份
- 不要将生产 `.db` 提交到仓库
- 备份时同时保留当前后端版本号

备份示例：

```bash
cp backend/data/projectman.db /backup/projectman-$(date +%F).db
```

## 3. 日志关注建议

关键日志来源：

- Spring Boot 应用启动日志
- 提醒分发日志
- 导入执行日志
- 异常处理日志

重点关键字：

- `dispatch reminder`
- `skip email reminder`
- `skip dingtalk send`
- `导入执行失败`
- `BAD_REQUEST`
- `FORBIDDEN`

## 4. 提醒通道运维

### 4.1 未配置 SMTP

现象：

- 邮件提醒不会外发
- 日志会打印 `mail sender is not configured`

处理：

- 检查 `spring.mail.*` 配置

### 4.2 未配置钉钉 webhook

现象：

- 钉钉提醒不会外发
- 日志会打印 `webhook is missing`

处理：

- 检查 `notification.channels.dingtalk.webhook`

### 4.3 只做预览不做定时分发

现象：

- 页面可以看提醒候选
- 系统不会自动执行提醒

处理：

- 打开 `notification.dispatch.enabled=true`

### 4.4 通道校验接口

推荐在部署后执行：

```bash
curl http://127.0.0.1:8080/api/notifications/channels/status
curl "http://127.0.0.1:8080/api/notifications/channels/verify?channel=EMAIL"
curl "http://127.0.0.1:8080/api/notifications/channels/verify?channel=DINGTALK"
```

## 5. 导入故障排查

### 5.1 导入预览失败

常见原因：

- 文件格式不对
- Excel 表头被改动
- JSON 结构不符合模板

### 5.2 导入执行失败

常见原因：

- 项目不存在
- 周期不存在
- 责任人不存在
- 时间格式不对
- 唯一键冲突

处理建议：

1. 先看导入预览错误明细
2. 再看最近批次历史
3. 再看后端异常日志

## 6. 权限问题排查

系统当前基于 `X-User-Id` 做轻量权限判断。

如果出现 `403 FORBIDDEN`：

优先检查：

- 当前操作者是谁
- 当前角色是否拥有 `MANAGE_*` 权限
- 是否误用了普通开发/测试账号执行管理动作

## 7. 常用健康检查

建议最少执行以下检查：

### 7.1 接口可用性

```bash
curl http://127.0.0.1:8080/api/session/me
curl "http://127.0.0.1:8080/api/reports/burndown?scopeType=ITERATION"
curl http://127.0.0.1:8080/actuator/health
curl http://127.0.0.1:8080/actuator/prometheus
```

### 7.2 前端资源

确认：

- `frontend/dist/index.html` 存在
- Nginx 可正常回源

### 7.3 提醒候选

```bash
curl "http://127.0.0.1:8080/api/notifications/reminders/preview?at=2026-04-18%2012:00:00"
```

### 7.4 导入适配器

```bash
curl http://127.0.0.1:8080/api/imports/adapters
```

## 8. 建议监控项

- 后端进程是否存活
- SQLite 文件大小变化
- 导入失败批次数
- 提醒分发失败次数
- 逾期任务数量变化
- 高负载成员数量变化

仓库已落地：

- `ops/prometheus/prometheus.yml`
- `ops/prometheus/alerts/projectman-rules.yml`
- `ops/alertmanager/alertmanager.yml`
- `scripts/ops/check-health.sh`
- `scripts/ops/check-alerting.sh`

## 9. 生产使用建议

- 每次升级前先备份数据库
- 先在预发环境验证导入模板
- 先验证提醒通道，再开启定时分发
- 对于禅道接入，必须按版本做单独适配，不建议直接连生产库
