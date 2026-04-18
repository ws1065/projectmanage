# API Overview

## 报表

- `GET /api/reports/burndown?scopeType=ITERATION|RESEARCH`
- `GET /api/reports/team-load?scopeType=ITERATION|RESEARCH&teamCode=...`

## 需求

- `GET /api/requirements/{requirementId}/lifecycle`

## 提醒

- `GET /api/notifications/configs`
- `POST /api/notifications/configs`
- `GET /api/notifications/reminders/preview?at=yyyy-MM-dd HH:mm:ss`
- `POST /api/notifications/reminders/dispatch?at=yyyy-MM-dd HH:mm:ss`

## 导入

- `GET /api/imports/adapters`
- `GET /api/imports/batches`
- `GET /api/imports/template?sourceType=EXCEL|GIT|ZENTAO`
- `POST /api/imports/preview`
  - `multipart/form-data`
  - 参数：`sourceType`、`file`
- `POST /api/imports/execute`
  - `multipart/form-data`
  - 参数：`sourceType`、`file`、`operatorUserId`

## 说明

- `EXCEL`：支持模板下载、预览、执行导入
- `GIT`：支持 JSON 模板下载、预览、执行导入
- `ZENTAO`：当前只提供模板骨架和接口预留，不执行落库
