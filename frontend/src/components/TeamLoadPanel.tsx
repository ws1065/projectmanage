import { Alert, Card, List, Progress, Skeleton, Space, Tag, Typography } from 'antd';
import { useEffect, useMemo, useState } from 'react';
import type { ScopeType, TeamLoadMember, TeamLoadSnapshot } from '../types/report';

const { Paragraph, Text, Title } = Typography;

interface TeamLoadPanelProps {
  scopeType: ScopeType;
  teamCode: string;
  request: (scopeType: ScopeType, teamCode: string) => Promise<TeamLoadSnapshot>;
}

export function TeamLoadPanel({ scopeType, teamCode, request }: TeamLoadPanelProps) {
  const [payload, setPayload] = useState<TeamLoadSnapshot | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);

    request(scopeType, teamCode)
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
        setError(requestError.message || '团队负载数据加载失败');
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, [request, scopeType, teamCode]);

  const topMembers = useMemo(() => {
    if (!payload) {
      return [];
    }
    return [...payload.members].sort((left, right) => right.averageLoad - left.averageLoad);
  }, [payload]);

  return (
    <Card className="panel-card load-panel-card" styles={{ body: { padding: 24 } }}>
      {loading ? <Skeleton active paragraph={{ rows: 14 }} /> : null}
      {error ? <Alert type="error" message={error} showIcon /> : null}

      {!loading && !error && payload ? (
        <Space direction="vertical" size={18} style={{ width: '100%' }}>
          <div className="panel-header">
            <div>
              <Title level={3} style={{ margin: 0 }}>
                团队负载观测
              </Title>
              <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
                {payload.teamName} / {payload.monthLabel}
              </Paragraph>
            </div>
            <div className="load-panel-tags">
              <Tag color="geekblue">平均 {payload.averageLoad}%</Tag>
              <Tag color={payload.peakLoad >= 120 ? 'error' : 'success'}>峰值 {payload.peakLoad}%</Tag>
            </div>
          </div>

          <div className="load-kpi-grid">
            <LoadKpiTile label="平均负载" value={`${payload.averageLoad}%`} hint="团队整体日均占用" />
            <LoadKpiTile label="峰值负载" value={`${payload.peakLoad}%`} hint="跨项目重叠最高点" />
            <LoadKpiTile label="空闲阈值" value={`${payload.freeThreshold}%`} hint="低于该值视为可调度" />
          </div>

          <div className="load-heatmap">
            <div className="load-calendar-row load-calendar-head">
              <div className="member-cell member-cell-head">成员</div>
              {payload.calendar.map((date) => (
                <div key={date} className="load-cell load-cell-head">
                  {date}
                </div>
              ))}
            </div>

            {topMembers.map((member) => (
              <LoadMemberRow key={member.id} member={member} />
            ))}
          </div>

          <div className="load-side-by-side">
            <div className="load-list-card">
              <Text strong>当前可调度</Text>
              <List
                split={false}
                dataSource={payload.freeMembers}
                renderItem={(member) => (
                  <List.Item className="load-list-item">
                    <div>
                      <strong>{member.name}</strong>
                      <Paragraph type="secondary" style={{ margin: '2px 0 0' }}>
                        {member.role}
                      </Paragraph>
                    </div>
                    <Tag color="success">{member.availability}</Tag>
                  </List.Item>
                )}
              />
            </div>

            <div className="load-list-card">
              <Text strong>超负荷预警</Text>
              <List
                split={false}
                dataSource={payload.overloadedMembers}
                renderItem={(member) => (
                  <List.Item className="load-list-item">
                    <div>
                      <strong>{member.name}</strong>
                      <Paragraph type="secondary" style={{ margin: '2px 0 0' }}>
                        {member.role}
                      </Paragraph>
                    </div>
                    <Tag color="error">{member.peakLoad}% / {member.reason}</Tag>
                  </List.Item>
                )}
              />
            </div>
          </div>

          <div className="insight-list">
            {payload.insights.map((insight) => (
              <div key={insight} className="insight-item">
                <span className="insight-dot" />
                <Text>{insight}</Text>
              </div>
            ))}
          </div>
        </Space>
      ) : null}
    </Card>
  );
}

function LoadMemberRow({ member }: { member: TeamLoadMember }) {
  return (
    <div className="load-calendar-row">
      <div className="member-cell">
        <strong>{member.name}</strong>
        <span>{member.role}</span>
        <Tag bordered={false} color={member.averageLoad >= 100 ? 'error' : 'blue'}>
          均值 {member.averageLoad}%
        </Tag>
      </div>
      {member.dailyLoads.map((load, index) => (
        <div key={`${member.id}-${index}`} className={`load-cell ${resolveLoadClass(load)}`}>
          <span>{load}</span>
        </div>
      ))}
    </div>
  );
}

function LoadKpiTile({ label, value, hint }: { label: string; value: string; hint: string }) {
  const number = Number.parseFloat(value);
  return (
    <div className="load-kpi-tile">
      <span>{label}</span>
      <strong>{value}</strong>
      <Progress
        percent={Number.isNaN(number) ? 0 : Math.min(number, 100)}
        showInfo={false}
        strokeColor={number >= 90 ? '#ba4e34' : '#244b56'}
        trailColor="rgba(36, 31, 26, 0.08)"
      />
      <Text type="secondary">{hint}</Text>
    </div>
  );
}

function resolveLoadClass(load: number) {
  if (load >= 150) {
    return 'load-cell-critical';
  }
  if (load >= 100) {
    return 'load-cell-high';
  }
  if (load >= 50) {
    return 'load-cell-medium';
  }
  return 'load-cell-low';
}
