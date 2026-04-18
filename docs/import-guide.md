# Import Guide

## 1. 当前支持的导入源

- `EXCEL`
- `GIT`
- `ZENTAO` 接口预留

## 2. 通用导入流程

```mermaid
flowchart LR
    A[选择导入源] --> B[下载模板]
    B --> C[填写或生成数据]
    C --> D[上传文件]
    D --> E[预览校验]
    E --> F[执行导入]
    F --> G[查看批次历史]
```

## 3. Excel 导入

### 3.1 使用步骤

1. 打开导入中心
2. 选择 `Excel 批量导入`
3. 下载模板
4. 按模板填写
5. 上传文件并执行“预览”
6. 确认无误后执行导入

### 3.2 模板字段

- 项目名称
- 迭代名称或研究周期名称
- Requirement 标题
- Requirement 类型
- Task 标题
- Task 类型
- 责任人
- 协作角色
- 预估工时
- 计划开始时间
- 计划结束时间
- 优先级
- 描述
- 来源系统标识
- 来源单号或外部 ID

### 3.3 时间格式

统一使用：

```text
yyyy-MM-dd HH:mm:ss
```

示例：

```text
2026-04-21 09:00:00
```

## 4. Git 导入

### 4.1 适用方式

适合从：

- Git 提交生成的结构化 JSON
- 脚本生成的需求拆分结果
- 外部系统二次整理后的 JSON

### 4.2 JSON 示例

```json
[
  {
    "projectName": "Phoenix",
    "iterationName": "Phoenix 2.4.0",
    "requirementTitle": "Git 导入的需求",
    "requirementType": "PRODUCT",
    "taskTitle": "Git 导入任务",
    "taskType": "DEV_TASK",
    "assignee": "Ming",
    "collaboratorRole": "开发",
    "estimatedHours": 6,
    "plannedStartTime": "2026-04-21 09:00:00",
    "plannedEndTime": "2026-04-21 18:00:00",
    "priority": 2,
    "description": "来自 Git 导出的结构化任务",
    "sourceSystem": "GIT",
    "externalId": "git-task-template-001"
  }
]
```

## 5. 禅道导入

当前策略：

- 已提供模板骨架
- 已保留适配器接口
- 当前不直接执行落库

原因：

- 禅道不同版本表结构差异大
- 字段语义和扩展字段不稳定

建议：

1. 明确禅道版本
2. 先输出版本对应的数据映射
3. 再为该版本单独实现 `ZentaoImportAdapter`

## 6. 预览校验规则

预览阶段会检查：

- 项目是否存在
- 周期是否存在
- 责任人是否存在
- 预估工时是否为数值
- 计划开始/结束时间是否有效
- 结束时间是否早于开始时间

## 7. 执行导入后的结果

执行成功后会：

- 生成导入批次记录
- 落库 Requirement / Task
- 更新 Requirement 预估工时汇总
- 在导入中心可查看最近批次历史

## 8. 常见失败原因

### 8.1 项目不存在

处理：

- 先到基础管理工作区创建项目

### 8.2 周期不存在

处理：

- 先到基础管理工作区创建迭代 / 研究周期

### 8.3 责任人不存在

处理：

- 先补团队成员

### 8.4 外部 ID 冲突

处理：

- 检查 `sourceSystem + externalId` 是否重复

## 9. 建议导入顺序

1. 先维护团队
2. 再维护项目
3. 再维护周期
4. 最后导入 Requirement / Task
