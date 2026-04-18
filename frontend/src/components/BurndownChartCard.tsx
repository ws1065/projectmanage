import { Alert, Card, Skeleton, Space, Statistic, Tag, Typography } from 'antd';
import ReactEChartsCore from 'echarts-for-react/lib/core';
import { useDeferredValue, useEffect, useState } from 'react';
import { buildBurndownOption } from './burndownOption';
import { echarts } from '../lib/echarts';
import type { BurndownPayload } from '../types/report';

const { Paragraph, Text, Title } = Typography;

interface BurndownChartCardProps {
  title: string;
  subtitle: string;
  request: () => Promise<BurndownPayload>;
}

export function BurndownChartCard({ title, subtitle, request }: BurndownChartCardProps) {
  const [payload, setPayload] = useState<BurndownPayload | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const deferredPayload = useDeferredValue(payload);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);

    request()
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
        setError(requestError.message || '燃尽图数据加载失败');
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, [request]);

  return (
    <Card className="panel-card" styles={{ body: { padding: 24 } }}>
      <div className="chart-card-header">
        <div>
          <Title level={3} style={{ margin: 0 }}>
            {title}
          </Title>
          <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
            {subtitle}
          </Paragraph>
        </div>
        {deferredPayload ? (
          <div className="chart-badges">
            <Tag color="processing">总预估 {deferredPayload.totalEstimatedHours}h</Tag>
            <Tag color={deferredPayload.delayedTaskCount > 0 ? 'error' : 'success'}>
              延期 {deferredPayload.delayedTaskCount}
            </Tag>
            <Tag color="warning">剩余 {deferredPayload.remainingHours}h</Tag>
          </div>
        ) : null}
      </div>

      {loading ? <Skeleton active paragraph={{ rows: 8 }} /> : null}
      {error ? <Alert type="error" message={error} showIcon /> : null}

      {!loading && !error && deferredPayload ? (
        <Space direction="vertical" size={18} style={{ width: '100%' }}>
          <Space size={20} wrap>
            <Statistic title="迭代范围" value={deferredPayload.iterationName} valueStyle={{ fontSize: 20 }} />
            <Statistic title="观测类型" value={deferredPayload.scopeType === 'ITERATION' ? '产品迭代' : '技术研究'} />
            <Statistic title="剩余工时" value={deferredPayload.remainingHours} suffix="h" />
          </Space>

          <ReactEChartsCore
            echarts={echarts}
            option={buildBurndownOption(deferredPayload)}
            style={{ height: 360 }}
            notMerge
            lazyUpdate
          />

          <div className="chart-stage-grid">
            {deferredPayload.phases.map((phase) => (
              <div key={phase.phase} className="stage-chip">
                <strong>{phase.phase}</strong>
                <Text type="secondary">{phase.owner}</Text>
                <Paragraph style={{ margin: '6px 0 0' }}>{phase.estimatedHours}h</Paragraph>
              </div>
            ))}
          </div>
        </Space>
      ) : null}
    </Card>
  );
}
