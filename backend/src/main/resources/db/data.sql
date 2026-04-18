INSERT OR IGNORE INTO team (id, team_code, team_name, description, deleted, created_at, updated_at) VALUES
    (1, 'phoenix-core', 'Phoenix 交付团队', '负责 Phoenix 产品线交付', 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (2, 'ai-lab', 'AI 研究组', '负责研究类需求与实验验证', 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00');

INSERT OR IGNORE INTO role (id, role_code, role_name, description, deleted, created_at, updated_at) VALUES
    (1, 'PM', '产品经理', '负责需求设计与评审', 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (2, 'ARCHITECT', '架构师', '负责架构设计与评审', 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (3, 'UI', 'UI', '负责交互和视觉设计', 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (4, 'DEV', '开发', '负责研发和缺陷修复', 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (5, 'QA', '测试', '负责测试点设计与执行', 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (6, 'RESEARCH', '研究负责人', '负责研究任务与结论输出', 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00');

INSERT OR IGNORE INTO user (id, username, display_name, email, ding_talk_user_id, primary_team_id, enabled, deleted, created_at, updated_at) VALUES
    (11, 'helen', 'Helen', 'helen@projectman.local', 'helen-ding', 1, 1, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (12, 'lina', 'Lina', 'lina@projectman.local', 'lina-ding', 1, 1, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (13, 'luna', 'Luna', 'luna@projectman.local', 'luna-ding', 1, 1, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (14, 'ming', 'Ming', 'ming@projectman.local', 'ming-ding', 1, 1, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (15, 'yuki', 'Yuki', 'yuki@projectman.local', 'yuki-ding', 1, 1, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (21, 'iris', 'Iris', 'iris@projectman.local', 'iris-ding', 2, 1, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (22, 'shawn', 'Shawn', 'shawn@projectman.local', 'shawn-ding', 2, 1, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (23, 'ivy', 'Ivy', 'ivy@projectman.local', 'ivy-ding', 2, 1, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (24, 'neo', 'Neo', 'neo@projectman.local', 'neo-ding', 2, 1, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00');

INSERT OR IGNORE INTO user_team (id, user_id, team_id, is_primary, created_at) VALUES
    (1, 11, 1, 1, '2026-04-01 09:00:00'),
    (2, 12, 1, 1, '2026-04-01 09:00:00'),
    (3, 13, 1, 1, '2026-04-01 09:00:00'),
    (4, 14, 1, 1, '2026-04-01 09:00:00'),
    (5, 15, 1, 1, '2026-04-01 09:00:00'),
    (6, 21, 2, 1, '2026-04-01 09:00:00'),
    (7, 22, 2, 1, '2026-04-01 09:00:00'),
    (8, 23, 2, 1, '2026-04-01 09:00:00'),
    (9, 24, 2, 1, '2026-04-01 09:00:00');

INSERT OR IGNORE INTO user_role (id, user_id, role_id, team_id, created_at) VALUES
    (1, 11, 1, 1, '2026-04-01 09:00:00'),
    (2, 12, 2, 1, '2026-04-01 09:00:00'),
    (3, 13, 3, 1, '2026-04-01 09:00:00'),
    (4, 14, 4, 1, '2026-04-01 09:00:00'),
    (5, 15, 5, 1, '2026-04-01 09:00:00'),
    (6, 21, 6, 2, '2026-04-01 09:00:00'),
    (7, 22, 6, 2, '2026-04-01 09:00:00'),
    (8, 23, 6, 2, '2026-04-01 09:00:00'),
    (9, 24, 4, 2, '2026-04-01 09:00:00');

INSERT OR IGNORE INTO project (id, project_code, project_name, team_id, owner_user_id, project_type, status, description, planned_start_date, planned_end_date, actual_start_date, actual_end_date, deleted, created_at, updated_at) VALUES
    (1, 'PHOENIX', 'Phoenix', 1, 11, 'PRODUCT', 'ACTIVE', '消息与渠道产品线', '2026-04-01', '2026-04-30', '2026-04-01', NULL, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00'),
    (2, 'BEACON-LAB', 'Beacon Lab', 2, 21, 'RESEARCH', 'ACTIVE', 'AI 研究实验项目', '2026-04-01', '2026-04-30', '2026-04-01', NULL, 0, '2026-04-01 09:00:00', '2026-04-01 09:00:00');

INSERT OR IGNORE INTO iteration (id, project_id, iteration_code, iteration_name, iteration_type, status, owner_user_id, planned_start_date, planned_end_date, actual_start_date, actual_end_date, delay_reason, description, deleted, created_at, updated_at) VALUES
    (1001, 1, 'PHX-2.4.0', 'Phoenix 2.4.0', 'ITERATION', 'IN_PROGRESS', 11, '2026-04-14', '2026-04-22', '2026-04-14', NULL, NULL, 'Phoenix 2.4.0 发版窗口', 0, '2026-04-10 09:00:00', '2026-04-18 10:00:00'),
    (1002, 2, 'AI-SPIKE-0414', 'AI Indexer Spike', 'RESEARCH', 'IN_PROGRESS', 21, '2026-04-14', '2026-04-22', '2026-04-14', NULL, NULL, '向量索引研究周期', 0, '2026-04-10 09:00:00', '2026-04-18 10:00:00');

INSERT OR IGNORE INTO requirement (
    id, requirement_no, project_id, iteration_id, requirement_type, workflow_type, title, description,
    proposer_user_id, owner_user_id, current_phase, status, priority, estimated_hours, actual_hours,
    planned_start_time, planned_end_time, actual_start_time, actual_end_time, acceptance_result, deleted, created_at, updated_at
) VALUES
    (10101, 'REQ-PHX-10101', 1, 1001, 'PRODUCT', 'ITERATION', '统一消息中心 2.0', '统一短信、站内信和邮件出站通道。', 11, 14, '测试执行', 'IN_PROGRESS', 1, 72, 54, '2026-04-14 09:00:00', '2026-04-22 18:00:00', '2026-04-14 09:30:00', NULL, NULL, 0, '2026-04-12 10:20:00', '2026-04-18 16:40:00'),
    (10102, 'REQ-PHX-10102', 1, 1001, 'PRODUCT', 'ITERATION', '渠道监控看板改版', '用于支持渠道监控指标按维度下钻。', 11, 12, '开发执行', 'IN_PROGRESS', 2, 32, 18, '2026-04-15 09:00:00', '2026-04-22 18:00:00', '2026-04-15 09:00:00', NULL, NULL, 0, '2026-04-13 09:30:00', '2026-04-18 11:00:00'),
    (20201, 'REQ-LAB-20201', 2, 1002, 'RESEARCH', 'RESEARCH', '向量索引召回实验', '验证不同索引路径的召回和写入成本。', 21, 21, '结论沉淀', 'IN_PROGRESS', 1, 40, 31, '2026-04-14 09:00:00', '2026-04-23 18:00:00', '2026-04-14 09:00:00', NULL, NULL, 0, '2026-04-14 09:10:00', '2026-04-18 11:50:00'),
    (20202, 'REQ-LAB-20202', 2, 1002, 'RESEARCH', 'RESEARCH', '离线特征缓存 spike', '验证离线特征缓存策略对召回稳定性的影响。', 21, 22, '实验验证', 'IN_PROGRESS', 2, 28, 12, '2026-04-16 09:00:00', '2026-04-24 18:00:00', '2026-04-16 10:00:00', NULL, NULL, 0, '2026-04-15 10:00:00', '2026-04-18 10:20:00');

INSERT OR IGNORE INTO task (
    id, requirement_id, parent_task_id, project_id, iteration_id, title, description, task_type, phase, status, priority,
    assignee_user_id, reporter_user_id, reviewer_user_id, estimated_hours, actual_hours, planned_start_time, planned_end_time,
    actual_start_time, actual_end_time, overdue_flag, delay_reason, source_system, external_id, deleted, created_at, updated_at
) VALUES
    (5001, 10101, NULL, 1, 1001, '消息中心架构评审', '统一消息出站架构评审', 'ARCH_REVIEW', '架构评审', 'COMPLETED', 1, 12, 11, 11, 12, 12, '2026-04-14 09:00:00', '2026-04-14 18:00:00', '2026-04-14 09:00:00', '2026-04-14 17:30:00', 0, NULL, NULL, NULL, 0, '2026-04-12 11:00:00', '2026-04-14 17:30:00'),
    (5002, 10101, NULL, 1, 1001, '需求设计与验收标准', '产品设计与验收定义', 'PRODUCT_DESIGN', '产品设计', 'COMPLETED', 1, 11, 11, NULL, 10, 10, '2026-04-14 09:30:00', '2026-04-15 18:00:00', '2026-04-14 09:30:00', '2026-04-15 12:00:00', 0, NULL, NULL, NULL, 0, '2026-04-12 13:00:00', '2026-04-15 12:00:00'),
    (5003, 10101, NULL, 1, 1001, '消息中心 UI 定稿', '通知中心视觉与交互定稿', 'UI_DESIGN', 'UI 设计', 'COMPLETED', 2, 13, 11, NULL, 12, 10, '2026-04-14 10:00:00', '2026-04-15 18:00:00', '2026-04-14 10:00:00', '2026-04-15 16:30:00', 0, NULL, NULL, NULL, 0, '2026-04-12 13:30:00', '2026-04-15 16:30:00'),
    (5004, 10101, NULL, 1, 1001, '统一路由开发', '消息路由与配置中心整合', 'DEV_TASK', '开发执行', 'COMPLETED', 1, 14, 12, NULL, 16, 14, '2026-04-15 09:00:00', '2026-04-16 18:00:00', '2026-04-15 09:00:00', '2026-04-16 19:00:00', 0, NULL, NULL, NULL, 0, '2026-04-13 11:00:00', '2026-04-16 19:00:00'),
    (5005, 10101, NULL, 1, 1001, '重试补偿开发', '供应商限流补偿与重试机制', 'DEV_TASK', '开发执行', 'COMPLETED', 1, 14, 12, NULL, 16, 16, '2026-04-16 09:00:00', '2026-04-17 18:00:00', '2026-04-16 09:00:00', '2026-04-17 18:10:00', 0, NULL, NULL, NULL, 0, '2026-04-13 11:30:00', '2026-04-17 18:10:00'),
    (5006, 10101, NULL, 1, 1001, '测试点评估', '测试方案和回归点评估', 'TEST_DESIGN', '测试点评估', 'COMPLETED', 1, 15, 14, NULL, 8, 8, '2026-04-16 09:00:00', '2026-04-16 18:00:00', '2026-04-16 09:00:00', '2026-04-16 18:00:00', 0, NULL, NULL, NULL, 0, '2026-04-13 12:00:00', '2026-04-16 18:00:00'),
    (5007, 10101, NULL, 1, 1001, '渠道回放回归', '核心回归与短信回放验证', 'TEST_EXECUTE', '测试执行', 'IN_PROGRESS', 1, 15, 15, NULL, 20, NULL, '2026-04-17 09:00:00', '2026-04-22 18:00:00', '2026-04-17 09:00:00', NULL, 0, NULL, NULL, NULL, 0, '2026-04-14 09:00:00', '2026-04-18 16:40:00'),
    (5008, 10101, NULL, 1, 1001, '限流补偿缺陷修复', '短信通道限流补偿修复', 'BUG_FIX', '缺陷修复', 'IN_PROGRESS', 1, 14, 15, NULL, 12, NULL, '2026-04-17 14:00:00', '2026-04-18 18:00:00', '2026-04-17 14:30:00', NULL, 1, '外部供应商限流导致回归顺延半天。', NULL, NULL, 0, '2026-04-17 14:00:00', '2026-04-18 19:15:00'),
    (5009, 10102, NULL, 1, 1001, '监控大盘开发', '改造渠道监控大盘聚合接口', 'DEV_TASK', '开发执行', 'COMPLETED', 2, 14, 12, NULL, 8, 8, '2026-04-16 09:00:00', '2026-04-16 18:00:00', '2026-04-16 09:00:00', '2026-04-16 18:00:00', 0, NULL, NULL, NULL, 0, '2026-04-14 14:00:00', '2026-04-16 18:00:00'),
    (5010, 10102, NULL, 1, 1001, '监控看板联调回归', '验证大盘改版后的统计口径', 'TEST_EXECUTE', '测试执行', 'TODO', 2, 15, 11, NULL, 8, NULL, '2026-04-21 09:00:00', '2026-04-22 18:00:00', NULL, NULL, 0, NULL, NULL, NULL, 0, '2026-04-14 15:00:00', '2026-04-14 15:00:00'),
    (5011, 10102, NULL, 1, 1001, '看板视觉验收', '监控看板改版视觉确认', 'UI_REVIEW', 'UI 评审', 'COMPLETED', 3, 13, 11, NULL, 6, 5, '2026-04-17 10:00:00', '2026-04-17 18:00:00', '2026-04-17 10:00:00', '2026-04-17 15:00:00', 0, NULL, NULL, NULL, 0, '2026-04-15 09:00:00', '2026-04-17 15:00:00'),
    (5201, 20201, NULL, 2, 1002, '索引方案预研', '预研 HNSW 与 IVF 两类路径', 'RESEARCH_TASK', '方案预研', 'COMPLETED', 1, 21, 21, NULL, 14, 13, '2026-04-14 09:00:00', '2026-04-15 18:00:00', '2026-04-14 09:00:00', '2026-04-15 17:30:00', 0, NULL, NULL, NULL, 0, '2026-04-14 09:10:00', '2026-04-15 17:30:00'),
    (5202, 20201, NULL, 2, 1002, '大样本压测', '扩充样本集并观察写入/召回波动', 'RESEARCH_TASK', '实验验证', 'IN_PROGRESS', 1, 22, 21, NULL, 20, NULL, '2026-04-15 09:00:00', '2026-04-18 18:00:00', '2026-04-15 09:00:00', NULL, 1, '实验集扩容导致压测窗口后移半天。', NULL, NULL, 0, '2026-04-15 09:00:00', '2026-04-18 11:50:00'),
    (5203, 20201, NULL, 2, 1002, '研究结论沉淀', '输出最终推荐方案与结论报告', 'RESEARCH_TASK', '结论沉淀', 'TODO', 1, 21, 21, NULL, 10, NULL, '2026-04-21 09:00:00', '2026-04-22 18:00:00', NULL, NULL, 0, NULL, NULL, NULL, 0, '2026-04-15 10:00:00', '2026-04-15 10:00:00'),
    (5204, 20201, NULL, 2, 1002, '平台压测支撑', '准备平台层压测环境', 'RESEARCH_TASK', '实验验证', 'COMPLETED', 2, 24, 21, NULL, 8, 8, '2026-04-16 09:00:00', '2026-04-17 18:00:00', '2026-04-16 09:00:00', '2026-04-17 18:00:00', 0, NULL, NULL, NULL, 0, '2026-04-15 10:30:00', '2026-04-17 18:00:00'),
    (5205, 20201, NULL, 2, 1002, '召回比对实验', '对比不同特征组合的召回结果', 'RESEARCH_TASK', '实验验证', 'IN_PROGRESS', 2, 23, 21, NULL, 8, NULL, '2026-04-17 09:00:00', '2026-04-18 18:00:00', '2026-04-17 09:00:00', NULL, 0, NULL, NULL, NULL, 0, '2026-04-16 10:00:00', '2026-04-18 10:00:00'),
    (5210, 20202, NULL, 2, 1002, '离线缓存策略验证', '验证缓存命中率与召回抖动', 'RESEARCH_TASK', '实验验证', 'IN_PROGRESS', 2, 22, 21, NULL, 12, NULL, '2026-04-16 10:00:00', '2026-04-18 18:00:00', '2026-04-16 10:30:00', NULL, 0, NULL, NULL, NULL, 0, '2026-04-15 10:00:00', '2026-04-18 10:20:00'),
    (5211, 20202, NULL, 2, 1002, '缓存命中分析报告', '沉淀验证结论', 'RESEARCH_TASK', '结论沉淀', 'TODO', 3, 21, 21, NULL, 6, NULL, '2026-04-22 09:00:00', '2026-04-24 18:00:00', NULL, NULL, 0, NULL, NULL, NULL, 0, '2026-04-16 09:00:00', '2026-04-16 09:00:00');

INSERT OR IGNORE INTO comment_log (id, entity_type, entity_id, requirement_id, task_id, action_type, comment_type, operator_user_id, content, meta_json, created_at) VALUES
    (9001, 'REQUIREMENT', 10101, 10101, NULL, 'CREATED', 'SYSTEM', 11, '创建 Phoenix 2.4.0 消息中心迭代需求。', NULL, '2026-04-12 10:20:00'),
    (9002, 'TASK', 5001, 10101, 5001, 'REVIEW_PASSED', 'REVIEW', 12, '消息收敛到统一出站通道，确认分层和异步补偿方案。', NULL, '2026-04-12 15:40:00'),
    (9003, 'REQUIREMENT', 10101, 10101, NULL, 'TASK_SPLIT', 'SYSTEM', 14, '共拆分 8 个开发任务、2 个测试任务、1 个缺陷修复保底任务。', NULL, '2026-04-13 11:00:00'),
    (9004, 'TASK', 5006, 10101, 5006, 'COMMENT', 'COMMENT', 15, '短信渠道回放链路需要增加大并发验证。', NULL, '2026-04-15 09:30:00'),
    (9005, 'TASK', 5008, 10101, 5008, 'OVERDUE', 'SYSTEM', 14, '外部供应商限流导致回归顺延半天，已补充延期原因。', NULL, '2026-04-17 19:15:00'),
    (9006, 'TASK', 5007, 10101, 5007, 'IN_PROGRESS', 'SYSTEM', 15, '核心回归已完成 80%，等待最后一轮渠道联调。', NULL, '2026-04-18 16:40:00'),
    (9011, 'REQUIREMENT', 10102, 10102, NULL, 'CREATED', 'SYSTEM', 11, '创建渠道监控看板改版需求。', NULL, '2026-04-13 09:30:00'),
    (9012, 'TASK', 5009, 10102, 5009, 'COMPLETE', 'SYSTEM', 14, '监控大盘接口改造完成。', NULL, '2026-04-16 18:00:00'),
    (9021, 'REQUIREMENT', 20201, 20201, NULL, 'CREATED', 'SYSTEM', 21, '建立 AI Indexer Spike 研究周期，并绑定两类索引实验路径。', NULL, '2026-04-14 09:10:00'),
    (9022, 'REQUIREMENT', 20201, 20201, NULL, 'TASK_SPLIT', 'SYSTEM', 21, '拆分为压测、召回比对、结论沉淀三类任务。', NULL, '2026-04-15 10:40:00'),
    (9023, 'TASK', 5202, 20201, 5202, 'COMMENT', 'COMMENT', 22, '向量维度超过 1536 后，写入成本上升明显，需要二次采样。', NULL, '2026-04-16 15:20:00'),
    (9024, 'TASK', 5202, 20201, 5202, 'OVERDUE', 'SYSTEM', 22, '实验集扩容导致压测窗口后移半天，已补充延期原因。', NULL, '2026-04-18 11:50:00'),
    (9031, 'REQUIREMENT', 20202, 20202, NULL, 'CREATED', 'SYSTEM', 21, '创建离线特征缓存 spike。', NULL, '2026-04-15 10:00:00'),
    (9032, 'TASK', 5210, 20202, 5210, 'IN_PROGRESS', 'SYSTEM', 22, '缓存命中率验证已进入实验中段。', NULL, '2026-04-18 10:20:00');

INSERT OR IGNORE INTO notification_config (
    id, config_name, channel, reminder_level, offset_unit, offset_value, repeat_enabled,
    repeat_interval_minutes, scope_type, scope_ref_id, target_type, enabled, created_at, updated_at
) VALUES
    (1, 'Phoenix 迭代到期预警', 'EMAIL', 'OWNER_AND_LEAD', 'HOUR', 12, 1, 180, 'PROJECT', 1, 'TASK', 1, '2026-04-01 09:00:00', '2026-04-18 10:00:00'),
    (2, '研究任务逾期提醒', 'DINGTALK', 'OWNER', 'DAY', 1, 1, 240, 'PROJECT', 2, 'TASK', 1, '2026-04-01 09:00:00', '2026-04-18 10:00:00');
