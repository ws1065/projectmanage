import type { BurndownPayload, RequirementLifecyclePayload, ScopeType, TeamLoadSnapshot } from '../types/report';

export async function mockBurndownRequest(scopeType: ScopeType): Promise<BurndownPayload> {
  await delay(240);
  if (scopeType === 'RESEARCH') {
    return {
      iterationName: 'AI Indexer Spike',
      scopeType: 'RESEARCH',
      remainingHours: 10,
      totalEstimatedHours: 68,
      consumedHours: 58,
      completionRate: 85,
      delayedTaskCount: 1,
      riskSummary: '当前风险集中在向量索引压测，若实验样本继续扩张，需要补一天研究窗口。',
      nextCheckpoint: '04-23 14:00 / 输出结论评审',
      phases: [
        { phase: '方案预研', owner: 'Iris', estimatedHours: 14 },
        { phase: '实验验证', owner: 'Shawn', estimatedHours: 36 },
        { phase: '结论沉淀', owner: 'Iris', estimatedHours: 18 }
      ],
      records: [
        { date: '04-14', remainingHours: 68, completedHours: 0, idealRemainingHours: 68 },
        { date: '04-15', remainingHours: 61, completedHours: 7, idealRemainingHours: 56 },
        { date: '04-16', remainingHours: 52, completedHours: 16, idealRemainingHours: 44 },
        { date: '04-17', remainingHours: 42, completedHours: 26, idealRemainingHours: 32 },
        { date: '04-18', remainingHours: 28, completedHours: 40, idealRemainingHours: 20 },
        { date: '04-21', remainingHours: 16, completedHours: 52, idealRemainingHours: 8 },
        { date: '04-22', remainingHours: 10, completedHours: 58, idealRemainingHours: 0 }
      ]
    };
  }

  return {
    iterationName: 'Phoenix 2.4.0',
    scopeType: 'ITERATION',
    remainingHours: 22,
    totalEstimatedHours: 164,
    consumedHours: 142,
    completionRate: 86,
    delayedTaskCount: 3,
    riskSummary: '延期主要来自短信渠道回放与供应商限流，当前风险集中在最后一轮联调。',
    nextCheckpoint: '04-22 18:30 / 发布窗口冻结',
    phases: [
      { phase: '架构评审', owner: 'Lina', estimatedHours: 12 },
      { phase: '开发执行', owner: 'Ming', estimatedHours: 96 },
      { phase: '测试与修复', owner: 'Yuki', estimatedHours: 56 }
    ],
    records: [
      { date: '04-14', remainingHours: 164, completedHours: 0, idealRemainingHours: 164 },
      { date: '04-15', remainingHours: 148, completedHours: 16, idealRemainingHours: 136 },
      { date: '04-16', remainingHours: 118, completedHours: 46, idealRemainingHours: 108 },
      { date: '04-17', remainingHours: 82, completedHours: 82, idealRemainingHours: 80 },
      { date: '04-18', remainingHours: 58, completedHours: 106, idealRemainingHours: 52 },
      { date: '04-21', remainingHours: 38, completedHours: 126, idealRemainingHours: 24 },
      { date: '04-22', remainingHours: 22, completedHours: 142, idealRemainingHours: 0 }
    ]
  };
}

export async function mockLifecycleRequest(requirementId: number): Promise<RequirementLifecyclePayload> {
  await delay(180);
  if (requirementId === 20201) {
    return {
      requirementId,
      title: '向量索引召回实验',
      type: 'RESEARCH',
      projectName: 'Beacon Lab',
      iterationName: 'AI Indexer Spike',
      owner: 'Iris',
      currentPhase: '结论沉淀',
      status: '进行中',
      estimatedHours: 40,
      actualHours: 31,
      delayedTaskCount: 1,
      bugFixHours: 0,
      acceptanceTarget: '04-23 18:00 输出研究结论与推荐方案',
      focusTasks: [
        { id: 'r1', title: '大样本压测补跑', owner: 'Shawn', status: '进行中', eta: '今天 19:00', riskLevel: 'HIGH' },
        { id: 'r2', title: '召回精度对比报告', owner: 'Iris', status: '待开始', eta: '明天 11:00', riskLevel: 'MEDIUM' }
      ],
      items: [
        {
          id: 'evt-r1',
          occurredAt: '2026-04-14 09:10',
          title: '研究需求创建',
          phase: '创建',
          type: 'SYSTEM',
          operator: 'Iris',
          status: '已创建',
          description: '建立 AI Indexer Spike 研究周期，并绑定两类索引实验路径。'
        },
        {
          id: 'evt-r2',
          occurredAt: '2026-04-15 10:40',
          title: '研究任务拆分完成',
          phase: '任务拆分',
          type: 'SYSTEM',
          operator: 'Iris',
          status: '已拆分',
          description: '拆分为压测、召回比对、结论沉淀三类任务。'
        },
        {
          id: 'evt-r3',
          occurredAt: '2026-04-16 15:20',
          title: '实验记录评论',
          phase: '实验验证',
          type: 'COMMENT',
          operator: 'Shawn',
          status: '进行中',
          description: '向量维度超过 1536 后，写入成本上升明显，需要二次采样。'
        },
        {
          id: 'evt-r4',
          occurredAt: '2026-04-18 11:50',
          title: '压测任务延期',
          phase: '实验验证',
          type: 'SYSTEM',
          operator: 'Shawn',
          status: '已延期',
          description: '实验集扩容导致压测窗口后移半天，已补充延期原因。'
        }
      ]
    };
  }

  return {
    requirementId,
    title: '统一消息中心 2.0',
    type: 'PRODUCT',
    projectName: 'Phoenix',
    iterationName: 'Phoenix 2.4.0',
    owner: 'Ming',
    currentPhase: '测试执行',
    status: '进行中',
    estimatedHours: 72,
    actualHours: 54,
    delayedTaskCount: 1,
    bugFixHours: 9,
    acceptanceTarget: '04-22 18:00 完成需求验收并进入发布',
    focusTasks: [
      { id: 'p1', title: '短信回放链路回归', owner: 'Yuki', status: '进行中', eta: '今天 17:30', riskLevel: 'HIGH' },
      { id: 'p2', title: '供应商限流补偿验证', owner: 'Ming', status: '待验证', eta: '今天 19:00', riskLevel: 'MEDIUM' },
      { id: 'p3', title: '发布前灰度清单', owner: 'Helen', status: '待确认', eta: '明天 10:00', riskLevel: 'LOW' }
    ],
    items: [
      {
        id: 'evt-1',
        occurredAt: '2026-04-12 10:20',
        title: '需求创建',
        phase: '创建',
        type: 'SYSTEM',
        operator: 'Helen',
        status: '已创建',
        description: '创建 Phoenix 2.4.0 消息中心迭代需求。'
      },
      {
        id: 'evt-2',
        occurredAt: '2026-04-12 15:40',
        title: '架构评审通过',
        phase: '架构评审',
        type: 'REVIEW',
        operator: 'Lina',
        status: '通过',
        description: '消息收敛到统一出站通道，确认分层和异步补偿方案。'
      },
      {
        id: 'evt-3',
        occurredAt: '2026-04-13 11:00',
        title: '任务拆分完成',
        phase: '技术拆解',
        type: 'SYSTEM',
        operator: 'Ming',
        status: '已拆分',
        description: '共拆分 8 个开发任务、2 个测试任务、1 个缺陷修复保底任务。'
      },
      {
        id: 'evt-4',
        occurredAt: '2026-04-15 09:30',
        title: '测试侧补充评论',
        phase: '测试点评估',
        type: 'COMMENT',
        operator: 'Yuki',
        status: '待执行',
        description: '短信渠道回放链路需要增加大并发验证。'
      },
      {
        id: 'evt-5',
        occurredAt: '2026-04-17 19:15',
        title: '缺陷修复延期',
        phase: '缺陷修复',
        type: 'SYSTEM',
        operator: 'Ming',
        status: '已延期',
        description: '外部供应商限流导致回归顺延半天，已补充延期原因。'
      },
      {
        id: 'evt-6',
        occurredAt: '2026-04-18 16:40',
        title: '测试执行中',
        phase: '测试执行',
        type: 'SYSTEM',
        operator: 'Yuki',
        status: '进行中',
        description: '核心回归已完成 80%，等待最后一轮渠道联调。'
      }
    ]
  };
}

export async function mockTeamLoadRequest(scopeType: ScopeType, teamCode: string): Promise<TeamLoadSnapshot> {
  await delay(210);

  const baseCalendar = ['04-14', '04-15', '04-16', '04-17', '04-18', '04-21', '04-22'];
  if (scopeType === 'RESEARCH') {
    return {
      teamCode,
      teamName: 'AI 研究组',
      monthLabel: '2026 年 4 月',
      averageLoad: 74,
      peakLoad: 132,
      freeThreshold: 30,
      calendar: baseCalendar,
      insights: [
        '研究侧峰值集中在压测和报告汇总同日，Shawn 在周五达到 132%。',
        'Ivy 和 Neo 在下周一之后负载低于 30%，可承接新一轮 spike。'
      ],
      freeMembers: [
        { name: 'Ivy', role: '算法工程师', availability: '未来 5 个工作日平均负载 24%' },
        { name: 'Neo', role: '平台工程师', availability: '未来 5 个工作日平均负载 18%' }
      ],
      overloadedMembers: [
        { name: 'Shawn', role: '研究工程师', peakLoad: 132, reason: '压测与实验数据清洗重叠' }
      ],
      members: [
        { id: 1, name: 'Iris', role: '研究负责人', projects: ['Beacon Lab'], averageLoad: 82, peakLoad: 108, dailyLoads: [80, 90, 95, 104, 86, 62, 58] },
        { id: 2, name: 'Shawn', role: '研究工程师', projects: ['Beacon Lab'], averageLoad: 96, peakLoad: 132, dailyLoads: [88, 92, 118, 132, 110, 74, 58] },
        { id: 3, name: 'Ivy', role: '算法工程师', projects: ['Beacon Lab'], averageLoad: 24, peakLoad: 40, dailyLoads: [0, 20, 36, 40, 28, 22, 20] },
        { id: 4, name: 'Neo', role: '平台工程师', projects: ['Phoenix', 'Beacon Lab'], averageLoad: 18, peakLoad: 28, dailyLoads: [10, 18, 24, 28, 22, 12, 12] }
      ]
    };
  }

  return {
    teamCode,
    teamName: 'Phoenix 交付团队',
    monthLabel: '2026 年 4 月',
    averageLoad: 91,
    peakLoad: 200,
    freeThreshold: 30,
    calendar: baseCalendar,
    insights: [
      'Ming 在 04-16 同时承担 Phoenix 和 Beacon 两条开发链路，单日峰值 200%。',
      'UI 与产品角色在 04-21 之后明显回落，可以承接下一迭代前置工作。'
    ],
    freeMembers: [
      { name: 'Luna', role: 'UI', availability: '未来 5 个工作日平均负载 22%' },
      { name: 'Helen', role: '产品经理', availability: '未来 5 个工作日平均负载 26%' }
    ],
    overloadedMembers: [
      { name: 'Ming', role: '开发', peakLoad: 200, reason: '跨项目重叠开发任务' },
      { name: 'Yuki', role: '测试', peakLoad: 148, reason: '回归执行与缺陷验证叠加' }
    ],
    members: [
      { id: 11, name: 'Helen', role: '产品经理', projects: ['Phoenix'], averageLoad: 26, peakLoad: 36, dailyLoads: [28, 30, 32, 36, 20, 18, 18] },
      { id: 12, name: 'Lina', role: '架构师', projects: ['Phoenix', 'Beacon'], averageLoad: 62, peakLoad: 84, dailyLoads: [82, 84, 74, 60, 56, 40, 38] },
      { id: 13, name: 'Luna', role: 'UI', projects: ['Phoenix'], averageLoad: 22, peakLoad: 48, dailyLoads: [48, 42, 30, 18, 6, 4, 6] },
      { id: 14, name: 'Ming', role: '开发', projects: ['Phoenix', 'Beacon'], averageLoad: 126, peakLoad: 200, dailyLoads: [130, 172, 200, 168, 122, 56, 34] },
      { id: 15, name: 'Yuki', role: '测试', projects: ['Phoenix'], averageLoad: 88, peakLoad: 148, dailyLoads: [46, 68, 104, 148, 122, 76, 52] }
    ]
  };
}

function delay(ms: number) {
  return new Promise((resolve) => {
    window.setTimeout(resolve, ms);
  });
}
