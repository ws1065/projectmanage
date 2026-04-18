import { Alert, Card, Segmented, Skeleton, Space, Tag, Timeline, Typography } from 'antd';
import dayjs from 'dayjs';
import { useEffect, useMemo, useState } from 'react';
import type { RequirementLifecycleItem, RequirementLifecyclePayload } from '../types/report';

const { Paragraph, Text, Title } = Typography;

interface RequirementLifecycleViewProps {
  requirementId: number;
  request: (requirementId: number) => Promise<RequirementLifecyclePayload>;
}

export function RequirementLifecycleView({ requirementId, request }: RequirementLifecycleViewProps) {
  const [payload, setPayload] = useState<RequirementLifecyclePayload | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [eventFilter, setEventFilter] = useState<'ALL' | 'SYSTEM' | 'COMMENT' | 'REVIEW'>('ALL');

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);

    request(requirementId)
      .then((response) => {
        if (!active) {
          return;
        }
        setPayload(response);
      })
      .catch((requestError: Error) => {
        if (!active) {
          return;
        }
        setError(requestError.message || '生命周期数据加载失败');
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, [requirementId, request]);

  const timelineItems = useMemo(() => {
    if (!payload) {
      return [];
    }
    return [...payload.items]
      .filter((item) => eventFilter === 'ALL' || item.type === eventFilter)
      .sort((left, right) => dayjs(right.occurredAt).valueOf() - dayjs(left.occurredAt).valueOf())
      .map((item) => ({
        color: resolveColor(item),
        children: <TimelineEventCard item={item} />
      }));
  }, [eventFilter, payload]);

  return (
    <Card className="panel-card timeline-panel" styles={{ body: { padding: 24 } }}>
      {loading ? <Skeleton active paragraph={{ rows: 12 }} /> : null}
      {error ? <Alert type="error" message={error} showIcon /> : null}

      {!loading && !error && payload ? (
        <Space direction="vertical" size={18} style={{ width: '100%' }}>
          <div>
            <Title level={3} style={{ margin: 0 }}>
              {payload.title}
            </Title>
            <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
              {payload.projectName} / {payload.iterationName}
            </Paragraph>
          </div>

          <div className="timeline-summary">
            <SummaryTile label="当前阶段" value={payload.currentPhase} />
            <SummaryTile label="状态" value={payload.status} />
            <SummaryTile label="预估 / 实际" value={`${payload.estimatedHours}h / ${payload.actualHours}h`} />
            <SummaryTile label="缺陷修复工时" value={`${payload.bugFixHours}h`} />
          </div>

          <Space wrap>
            <Tag color={payload.type === 'PRODUCT' ? 'processing' : 'gold'}>
              {payload.type === 'PRODUCT' ? '产品迭代' : '技术研究'}
            </Tag>
            <Tag color="blue">负责人 {payload.owner}</Tag>
            <Tag color={payload.delayedTaskCount > 0 ? 'error' : 'success'}>延期任务 {payload.delayedTaskCount}</Tag>
            <Tag color="purple">验收目标 {payload.acceptanceTarget}</Tag>
          </Space>

          <div className="focus-task-list">
            {payload.focusTasks.map((task) => (
              <div key={task.id} className="focus-task-card">
                <div>
                  <strong>{task.title}</strong>
                  <Paragraph type="secondary" style={{ margin: '4px 0 0' }}>
                    {task.owner} / {task.eta}
                  </Paragraph>
                </div>
                <Tag color={resolveRiskTag(task.riskLevel)}>{task.status}</Tag>
              </div>
            ))}
          </div>

          <Segmented
            block
            value={eventFilter}
            options={[
              { label: '全部', value: 'ALL' },
              { label: '系统动作', value: 'SYSTEM' },
              { label: '评论', value: 'COMMENT' },
              { label: '评审', value: 'REVIEW' }
            ]}
            onChange={(value) => setEventFilter(value as 'ALL' | 'SYSTEM' | 'COMMENT' | 'REVIEW')}
          />

          <Timeline mode="left" items={timelineItems} />
        </Space>
      ) : null}
    </Card>
  );
}

function SummaryTile({ label, value }: { label: string; value: string }) {
  return (
    <div className="summary-tile">
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

function TimelineEventCard({ item }: { item: RequirementLifecycleItem }) {
  return (
    <div className="timeline-event-card">
      <div className="timeline-event-meta">
        <Tag bordered={false}>{item.phase}</Tag>
        <Text strong>{item.title}</Text>
        <Text type="secondary">{item.operator}</Text>
      </div>
      <Paragraph>{item.description}</Paragraph>
      <Text type="secondary">
        {dayjs(item.occurredAt).format('MM-DD HH:mm')} / {item.status}
      </Text>
    </div>
  );
}

function resolveColor(item: RequirementLifecycleItem) {
  if (item.status.includes('延期')) {
    return '#d9534f';
  }
  if (item.type === 'COMMENT') {
    return '#244b56';
  }
  if (item.type === 'REVIEW') {
    return '#b48a2a';
  }
  return '#ba4e34';
}

function resolveRiskTag(riskLevel: 'LOW' | 'MEDIUM' | 'HIGH') {
  if (riskLevel === 'HIGH') {
    return 'error';
  }
  if (riskLevel === 'MEDIUM') {
    return 'warning';
  }
  return 'success';
}
