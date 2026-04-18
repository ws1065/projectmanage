import {
  Alert,
  Button,
  Card,
  DatePicker,
  Input,
  List,
  Segmented,
  Select,
  Space,
  Table,
  Typography,
  message
} from 'antd';
import dayjs from 'dayjs';
import { useEffect, useMemo, useState } from 'react';
import { downloadAuditCsv, downloadReport, fetchAuditLogs } from '../services/auditService';
import { fetchRequirementSummaries } from '../services/managementService';
import type { AuditLogEntry } from '../types/operations';
import type { ScopeType } from '../types/report';
import type { RequirementSummary } from '../types/management';
import type { SessionActor, SessionUser } from '../types/session';

const { Paragraph, Title } = Typography;
const { Search } = Input;
const { RangePicker } = DatePicker;

export function AuditAndExportWorkspace({
  actorId,
  actors,
  sessionUser
}: {
  actorId: number;
  actors: SessionActor[];
  sessionUser: SessionUser | null;
}) {
  const [entityType, setEntityType] = useState<string | undefined>();
  const [operatorUserId, setOperatorUserId] = useState<number | undefined>();
  const [actionType, setActionType] = useState<string | undefined>();
  const [dateRange, setDateRange] = useState<[dayjs.Dayjs | null, dayjs.Dayjs | null] | null>(null);
  const [keyword, setKeyword] = useState('');
  const [logs, setLogs] = useState<AuditLogEntry[]>([]);
  const [requirements, setRequirements] = useState<RequirementSummary[]>([]);
  const [requirementType, setRequirementType] = useState<string | undefined>();
  const [taskRequirementId, setTaskRequirementId] = useState<number | undefined>();
  const [taskAssigneeUserId, setTaskAssigneeUserId] = useState<number | undefined>();
  const [taskStatus, setTaskStatus] = useState<string | undefined>();
  const [taskKeyword, setTaskKeyword] = useState('');
  const [scopeType, setScopeType] = useState<ScopeType>('ITERATION');
  const [teamCode, setTeamCode] = useState('phoenix-core');
  const [exportFormat, setExportFormat] = useState<'csv' | 'xlsx'>('csv');
  const [loading, setLoading] = useState(true);
  const [downloading, setDownloading] = useState(false);
  const [apiMessage, contextHolder] = message.useMessage();

  const canViewAudit = sessionUser?.permissions.includes('VIEW_AUDIT') ?? false;
  const canExportReports = sessionUser?.permissions.includes('EXPORT_REPORTS') ?? false;
  const actorOptions = useMemo(
    () => actors.map((actor) => ({ label: `${actor.displayName} / ${actor.roles}`, value: actor.userId })),
    [actors]
  );
  const requirementOptions = useMemo(
    () => requirements.map((requirement) => ({
      label: `${requirement.requirementNo} / ${requirement.title}`,
      value: requirement.requirementId
    })),
    [requirements]
  );

  useEffect(() => {
    if (canViewAudit || canExportReports) {
      void reload();
    }
  }, [actorId, canViewAudit, canExportReports]);

  useEffect(() => {
    if (canViewAudit) {
      void loadLogs();
    }
  }, [entityType, operatorUserId, actionType, dateRange, keyword, canViewAudit]);

  async function reload() {
    setLoading(true);
    try {
      const [requirementResponse, logResponse] = await Promise.all([
        canExportReports ? fetchRequirementSummaries(undefined, undefined, actorId) : Promise.resolve([]),
        canViewAudit
          ? fetchAuditLogs({
              actorId,
              entityType,
              operatorUserId,
              actionType,
              dateFrom: formatDateBoundary(dateRange?.[0], 'start'),
              dateTo: formatDateBoundary(dateRange?.[1], 'end'),
              keyword: keyword || undefined,
              limit: 100
            })
          : Promise.resolve([])
      ]);
      setRequirements(requirementResponse);
      setLogs(logResponse);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '审计与导出工作区加载失败');
    } finally {
      setLoading(false);
    }
  }

  async function loadLogs() {
    try {
      const logResponse = await fetchAuditLogs({
        actorId,
        entityType,
        operatorUserId,
        actionType,
        dateFrom: formatDateBoundary(dateRange?.[0], 'start'),
        dateTo: formatDateBoundary(dateRange?.[1], 'end'),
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
        actorId,
        entityType,
        operatorUserId,
        actionType,
        dateFrom: formatDateBoundary(dateRange?.[0], 'start'),
        dateTo: formatDateBoundary(dateRange?.[1], 'end'),
        keyword: keyword || undefined,
        format: exportFormat
      });
      triggerDownload(blob, `audit-logs.${exportFormat}`);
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
      const params: Record<string, string> = {
        format: exportFormat
      };
      if (type === 'requirements') {
        if (requirementType) {
          params.requirementType = requirementType;
        }
        if (keyword) {
          params.keyword = keyword;
        }
      }
      if (type === 'tasks') {
        if (taskRequirementId) {
          params.requirementId = String(taskRequirementId);
        }
        if (taskAssigneeUserId) {
          params.assigneeUserId = String(taskAssigneeUserId);
        }
        if (taskStatus) {
          params.status = taskStatus;
        }
        if (taskKeyword) {
          params.keyword = taskKeyword;
        }
      }
      if (type === 'burndown') {
        params.scopeType = scopeType;
      }
      if (type === 'team-load') {
        params.scopeType = scopeType;
        params.teamCode = teamCode;
      }
      const blob = await downloadReport(type, actorId, params);
      triggerDownload(blob, `${type}.${exportFormat}`);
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
      {!canViewAudit && !canExportReports ? (
        <Alert type="warning" showIcon message="当前角色没有审计或报表导出权限。" />
      ) : (
        <>
          <div className="workspace-head">
            <div>
              <Title level={2} style={{ margin: 0 }}>
                审计与导出工作区
              </Title>
              <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
                对审计日志做精细筛选，并导出需求、任务、燃尽和团队负载报表。
              </Paragraph>
            </div>
          </div>

          <Space wrap>
            <Segmented
              value={exportFormat}
              options={[
                { label: 'CSV', value: 'csv' },
                { label: 'Excel', value: 'xlsx' }
              ]}
              onChange={(value) => setExportFormat(value as 'csv' | 'xlsx')}
            />
          </Space>

          {canViewAudit ? (
            <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
              <Space direction="vertical" size={18} style={{ width: '100%' }}>
                <div className="panel-header">
                  <div>
                    <Title level={4} style={{ margin: 0 }}>
                      审计筛选
                    </Title>
                    <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                      支持按实体、动作、操作者、日期范围和关键词筛选日志。
                    </Paragraph>
                  </div>
                  <Button type="primary" onClick={() => void handleDownloadAudit()} loading={downloading}>
                    导出审计 {exportFormat.toUpperCase()}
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
                    <span>动作类型</span>
                    <Select
                      allowClear
                      value={actionType}
                      options={[
                        { label: '创建', value: 'CREATED' },
                        { label: '更新', value: 'UPDATE' },
                        { label: '开始', value: 'START' },
                        { label: '完成', value: 'COMPLETE' },
                        { label: '延期', value: 'OVERDUE' },
                        { label: '评论', value: 'COMMENT' }
                      ]}
                      onChange={setActionType}
                      placeholder="选择动作"
                    />
                  </div>
                  <div className="filter-item">
                    <span>操作者</span>
                    <Select allowClear value={operatorUserId} options={actorOptions} onChange={setOperatorUserId} placeholder="选择操作者" />
                  </div>
                  <div className="filter-item">
                    <span>日期范围</span>
                    <RangePicker
                      style={{ width: '100%' }}
                      value={dateRange}
                      onChange={(value) => setDateRange(value as [dayjs.Dayjs | null, dayjs.Dayjs | null] | null)}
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
          ) : null}

          {canExportReports ? (
            <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
              <Space direction="vertical" size={18} style={{ width: '100%' }}>
                <div className="panel-header">
                  <div>
                    <Title level={4} style={{ margin: 0 }}>
                      报表导出
                    </Title>
                    <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                      现在支持 CSV / Excel 两种格式，并且可按需求和任务条件过滤。
                    </Paragraph>
                  </div>
                </div>

                <Alert type="info" showIcon message="任务报表支持按需求、负责人、状态和关键词导出；燃尽与团队负载继续按范围导出。" />

                <div className="filter-grid">
                  <div className="filter-item">
                    <span>需求类型</span>
                    <Segmented
                      value={requirementType ?? 'ALL'}
                      options={[
                        { label: '全部', value: 'ALL' },
                        { label: '产品迭代', value: 'PRODUCT' },
                        { label: '技术研究', value: 'RESEARCH' }
                      ]}
                      onChange={(value: string) => setRequirementType(value === 'ALL' ? undefined : value)}
                    />
                  </div>
                  <div className="filter-item">
                    <span>任务所属需求</span>
                    <Select allowClear value={taskRequirementId} options={requirementOptions} onChange={setTaskRequirementId} placeholder="选择需求" />
                  </div>
                  <div className="filter-item">
                    <span>任务负责人</span>
                    <Select allowClear value={taskAssigneeUserId} options={actorOptions} onChange={setTaskAssigneeUserId} placeholder="选择负责人" />
                  </div>
                  <div className="filter-item">
                    <span>任务状态</span>
                    <Select
                      allowClear
                      value={taskStatus}
                      options={[
                        { label: '待开始', value: 'TODO' },
                        { label: '进行中', value: 'IN_PROGRESS' },
                        { label: '已完成', value: 'COMPLETED' }
                      ]}
                      onChange={setTaskStatus}
                      placeholder="选择状态"
                    />
                  </div>
                  <div className="filter-item">
                    <span>任务关键词</span>
                    <Search allowClear placeholder="搜索任务标题或需求标题" onSearch={setTaskKeyword} onChange={(event) => setTaskKeyword(event.target.value)} />
                  </div>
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
                    { key: 'requirements', title: '需求摘要报表', description: '按需求类型和关键词导出需求列表。' },
                    { key: 'tasks', title: '任务摘要报表', description: '按需求、负责人、状态、关键词导出任务。' },
                    { key: 'burndown', title: '燃尽图报表', description: '按产品迭代或技术研究导出燃尽数据。' },
                    { key: 'team-load', title: '团队负载报表', description: '按团队和范围导出成员负载热力数据。' }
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
                        下载 {exportFormat.toUpperCase()}
                      </Button>
                    </List.Item>
                  )}
                />
              </Space>
            </Card>
          ) : null}
        </>
      )}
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

function formatDateBoundary(value: dayjs.Dayjs | null | undefined, boundary: 'start' | 'end') {
  if (!value) {
    return undefined;
  }
  return value[boundary === 'start' ? 'startOf' : 'endOf']('day').format('YYYY-MM-DD HH:mm:ss');
}
