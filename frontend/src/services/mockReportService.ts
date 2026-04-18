import type { BurndownPayload, RequirementLifecyclePayload } from '../types/report';

export async function mockBurndownRequest(): Promise<BurndownPayload> {
  await delay(240);
  return {
    iterationName: 'Phoenix 2.4.0',
    scopeType: 'ITERATION',
    remainingHours: 22,
    totalEstimatedHours: 164,
    delayedTaskCount: 3,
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

function delay(ms: number) {
  return new Promise((resolve) => {
    window.setTimeout(resolve, ms);
  });
}
