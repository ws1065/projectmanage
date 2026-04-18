import {
  Alert,
  Button,
  Card,
  Input,
  List,
  Segmented,
  Select,
  Space,
  Table,
  Tag,
  Typography,
  message
} from 'antd';
import { useEffect, useMemo, useState } from 'react';
import { downloadAuditCsv, downloadReportCsv, fetchAuditLogs } from '../services/auditService';
import { fetchSessionActors } from '../services/sessionService';
import type { AuditLogEntry } from '../types/operations';
import type { SessionActor } from '../types/session';
import type { ScopeType } from '../types/report';

const { Paragraph, Title } = Typography;
const { Search } = Input;

export function AuditAndExportWorkspace() {
  const [entityType, setEntityType] = useState<string | undefined>();
  const [operatorUserId, setOperatorUserId] = useState<number | undefined>();
  const [keyword, setKeyword] = useState('');
  const [logs, setLogs] = useState<AuditLogEntry[]>([]);
  const [actors, setActors] = useState<SessionActor[]>([]);
  const [scopeType, setScopeType] = useState<ScopeType>('ITERATION');
  const [teamCode, setTeamCode] = useState('phoenix-core');
  const [loading, setLoading] = useState(true);
  const [downloading, setDownloading] = useState(false);
  const [apiMessage, contextHolder] = message.useMessage();

  useEffect(() => {
    void reload();
  }, []);

  useEffect(() => {
    void loadLogs();
  }, [entityType, operatorUserId, keyword]);

  const actorOptions = useMemo(
    () => actors.map((actor) => ({ label: `${actor.displayName} / ${actor.roles}`, value: actor.userId })),
    [actors]
  );

  async function reload() {
    setLoading(true);
    try {
      const [actorResponse, logResponse] = await Promise.all([
        fetchSessionActors(),
        fetchAuditLogs({ limit: 100 })
      ]);
      setActors(actorResponse);
      setLogs(logResponse);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '审计工作区加载失败');
    } finally {
      setLoading(false);
    }
  }

  async function loadLogs() {
    try {
      const logResponse = await fetchAuditLogs({
        entityType,
        operatorUserId,
        keyword: keyword || undefined,
        limit: 100
      });
      setLogs(logResponse);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '审计日志加载失败');
    }
  }

  async function handleDownloadAudit() {
    setDownloading(true);
    try {
      const blob = await downloadAuditCsv({
        entityType,
        operatorUserId,
        keyword: keyword || undefined
      });
      triggerDownload(blob, 'audit-logs.csv');
      apiMessage.success('审计日志已开始下载');
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '审计导出失败');
    } finally {
      setDownloading(false);
    }
  }

  async function handleDownloadReport(type: 'requirements' | 'tasks' | 'burndown' | 'team-load') {
    setDownloading(true);
    try {
      const params: Record<string, string> = {};
      if (type === 'burndown') {
        params.scopeType = scopeType;
      }
      if (type === 'team-load') {
        params.scopeType = scopeType;
        params.teamCode = teamCode;
      }
      const blob = await downloadReportCsv(type, params);
      triggerDownload(blob, `${type}.csv`);
      apiMessage.success('报表已开始下载');
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '报表导出失败');
    } finally {
      setDownloading(false);
    }
  }

  return (
    <div className="workspace-stack">
      {contextHolder}
      <div className="workspace-head">
        <div>
          <Title level={2} style={{ margin: 0 }}>
            审计与导出工作区
          </Title>
          <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
            查看系统动作日志，并下载需求、任务、燃尽和团队负载报表。
          </Paragraph>
        </div>
      </div>

      <div className="workspace-grid">
        <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
          <Space direction="vertical" size={18} style={{ width: '100%' }}>
            <div className="panel-header">
              <div>
                <Title level={4} style={{ margin: 0 }}>
                  审计筛选
                </Title>
                <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                  按实体类型、操作者和关键词筛选日志。
                </Paragraph>
              </div>
              <Button type="primary" onClick={() => void handleDownloadAudit()} loading={downloading}>
                导出审计 CSV
              </Button>
            </div>

            <div className="filter-grid">
              <div className="filter-item">
                <span>实体类型</span>
                <Segmented
                  value={entityType ?? 'ALL'}
                  options={[
                    { label: '全部', value: 'ALL' },
                    { label: '需求', value: 'REQUIREMENT' },
                    { label: '任务', value: 'TASK' }
                  ]}
                  onChange={(value: string) => setEntityType(value === 'ALL' ? undefined : value)}
                />
              </div>
              <div className="filter-item">
                <span>操作者</span>
                <Select
                  allowClear
                  value={operatorUserId}
                  options={actorOptions}
                  onChange={setOperatorUserId}
                  placeholder="选择操作者"
                />
              </div>
              <div className="filter-item">
                <span>关键词</span>
                <Search allowClear placeholder="搜索动作内容或关联标题" onSearch={setKeyword} onChange={(event) => setKeyword(event.target.value)} />
              </div>
            </div>

            <Table
              rowKey={(row) => row.id}
              pagination={{ pageSize: 8 }}
              columns={[
                { title: '时间', dataIndex: 'createdAt', width: 170 },
                { title: '实体', dataIndex: 'entityType', width: 100 },
                { title: '动作', dataIndex: 'actionType', width: 120 },
                { title: '操作者', dataIndex: 'operator', width: 120 },
                { title: '关联标题', dataIndex: 'relatedTitle' },
                { title: '内容', dataIndex: 'content' }
              ]}
              dataSource={logs}
            />
          </Space>
        </Card>

        <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
          <Space direction="vertical" size={18} style={{ width: '100%' }}>
            <div className="panel-header">
              <div>
                <Title level={4} style={{ margin: 0 }}>
                  报表导出
                </Title>
                <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                  导出的报表采用 CSV 格式，适合后续导入 Excel 或 BI 工具分析。
                </Paragraph>
              </div>
            </div>

            <Alert type="info" showIcon message="需求、任务、燃尽和团队负载导出均已接通真实后端接口。" />

            <div className="timeline-summary">
              <SummaryTile label="导出范围" value={scopeType === 'ITERATION' ? '产品迭代' : '技术研究'} />
              <SummaryTile label="团队" value={teamCode} />
            </div>

            <Space wrap>
              <Segmented
                value={scopeType}
                options={[
                  { label: '产品迭代', value: 'ITERATION' },
                  { label: '技术研究', value: 'RESEARCH' }
                ]}
                onChange={(value) => setScopeType(value as ScopeType)}
              />
              <Select
                value={teamCode}
                options={[
                  { label: 'Phoenix 交付团队', value: 'phoenix-core' },
                  { label: 'AI 研究组', value: 'ai-lab' }
                ]}
                onChange={setTeamCode}
              />
            </Space>

            <List
              split={false}
              dataSource={[
                { key: 'requirements', title: '需求摘要报表', description: '导出需求列表与当前阶段摘要' },
                { key: 'tasks', title: '任务摘要报表', description: '导出任务列表与工时状态' },
                { key: 'burndown', title: '燃尽图报表', description: '导出燃尽数据点' },
                { key: 'team-load', title: '团队负载报表', description: '导出成员负载与热力数据' }
              ]}
              renderItem={(item) => (
                <List.Item className="config-list-item">
                  <div>
                    <strong>{item.title}</strong>
                    <Paragraph type="secondary" style={{ margin: '4px 0 0' }}>
                      {item.description}
                    </Paragraph>
                  </div>
                  <Button onClick={() => void handleDownloadReport(item.key as 'requirements' | 'tasks' | 'burndown' | 'team-load')} loading={downloading}>
                    下载 CSV
                  </Button>
                </List.Item>
              )}
            />
          </Space>
        </Card>
      </div>
    </div>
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

function triggerDownload(blob: Blob, fileName: string) {
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}
