import {
  AppstoreOutlined,
  BarChartOutlined,
  ClockCircleOutlined,
  FilterOutlined,
  MailOutlined,
  ProfileOutlined,
  SafetyCertificateOutlined,
  ReadOutlined,
  RiseOutlined,
  TeamOutlined,
  ThunderboltOutlined,
  UploadOutlined
} from '@ant-design/icons';
import { Alert, Button, Card, Col, Layout, Row, Segmented, Select, Space, Statistic, Tag, Typography } from 'antd';
import { useEffect, useMemo, useState, useTransition } from 'react';
import { BurndownChartCard } from './components/BurndownChartCard';
import { AuditAndExportWorkspace } from './components/AuditAndExportWorkspace';
import { ImportCenterPanel } from './components/ImportCenterPanel';
import { ManagementWorkspace } from './components/ManagementWorkspace';
import { NotificationSettingsPanel } from './components/NotificationSettingsPanel';
import { RequirementHub } from './components/RequirementHub';
import { RequirementLifecycleView } from './components/RequirementLifecycleView';
import { TaskWorkspace } from './components/TaskWorkspace';
import { TeamLoadPanel } from './components/TeamLoadPanel';
import { fetchBurndownReport, fetchRequirementLifecycle, fetchTeamLoad } from './services/reportService';
import { fetchSessionActors, fetchSessionMe } from './services/sessionService';
import type { ScopeType } from './types/report';
import type { SessionActor, SessionUser } from './types/session';

const { Content } = Layout;
const { Paragraph, Text, Title } = Typography;

const scopeOptions = [
  { label: '产品迭代', value: 'ITERATION' },
  { label: '技术研究', value: 'RESEARCH' }
];

const teamOptions = [
  { label: 'Phoenix 交付团队', value: 'phoenix-core' },
  { label: 'AI 研究组', value: 'ai-lab' }
];

const requirementOptions: Record<ScopeType, Array<{ label: string; value: number }>> = {
  ITERATION: [
    { label: '统一消息中心 2.0', value: 10101 },
    { label: '渠道监控看板改版', value: 10102 }
  ],
  RESEARCH: [
    { label: '向量索引召回实验', value: 20201 },
    { label: '离线特征缓存 spike', value: 20202 }
  ]
};

export default function App() {
  const [isPending, startTransition] = useTransition();
  const [workspaceMode, setWorkspaceMode] = useState<'DASHBOARD' | 'MANAGEMENT' | 'REQUIREMENTS' | 'TASKS' | 'NOTIFICATIONS' | 'IMPORTS' | 'AUDIT'>('DASHBOARD');
  const [actorId, setActorId] = useState<number>(11);
  const [actors, setActors] = useState<SessionActor[]>([]);
  const [sessionUser, setSessionUser] = useState<SessionUser | null>(null);
  const [scope, setScope] = useState<ScopeType>('ITERATION');
  const [team, setTeam] = useState<string>('phoenix-core');
  const [selectedRequirementId, setSelectedRequirementId] = useState<number>(10101);

  useEffect(() => {
    void loadSession();
  }, [actorId]);

  const currentRequirementOptions = requirementOptions[scope];
  const visibleWorkspaceOptions = useMemo(() => {
    const permissions = new Set(sessionUser?.permissions ?? []);
    return [
      { label: '交付观测台', value: 'DASHBOARD', icon: <BarChartOutlined /> },
      ...(permissions.has('VIEW_MANAGEMENT') ? [{ label: '基础管理', value: 'MANAGEMENT', icon: <AppstoreOutlined /> }] : []),
      { label: '需求协同', value: 'REQUIREMENTS', icon: <ReadOutlined /> },
      { label: '任务工作区', value: 'TASKS', icon: <ProfileOutlined /> },
      ...(permissions.has('VIEW_NOTIFICATIONS') ? [{ label: '提醒配置', value: 'NOTIFICATIONS', icon: <MailOutlined /> }] : []),
      ...(permissions.has('VIEW_IMPORTS') ? [{ label: '导入中心', value: 'IMPORTS', icon: <UploadOutlined /> }] : []),
      ...((permissions.has('VIEW_AUDIT') || permissions.has('EXPORT_REPORTS'))
        ? [{ label: '审计与导出', value: 'AUDIT', icon: <SafetyCertificateOutlined /> }]
        : [])
    ];
  }, [sessionUser]);

  useEffect(() => {
    if (!visibleWorkspaceOptions.some((item) => item.value === workspaceMode)) {
      setWorkspaceMode('DASHBOARD');
    }
  }, [visibleWorkspaceOptions, workspaceMode]);
  const dashboardMetrics = scope === 'ITERATION'
    ? [
        { icon: <ThunderboltOutlined />, label: '当前交付节奏', value: '86%', hint: '完成率 / 发布前冻结窗口' },
        { icon: <ClockCircleOutlined />, label: '剩余风险工时', value: '22h', hint: '含 3 个延期任务' },
        { icon: <TeamOutlined />, label: '团队峰值负载', value: '200%', hint: '跨项目冲突仍在' }
      ]
    : [
        { icon: <BarChartOutlined />, label: '研究结论进度', value: '85%', hint: '大样本压测待收尾' },
        { icon: <ClockCircleOutlined />, label: '剩余实验窗口', value: '10h', hint: '含 1 个延期任务' },
        { icon: <TeamOutlined />, label: '研究组峰值负载', value: '132%', hint: '压测与清洗重叠' }
      ];

  const burndownTitle = scope === 'ITERATION' ? 'Phoenix 2.4.0 迭代燃尽' : 'AI Indexer Spike 研究燃尽';
  const burndownSubtitle = scope === 'ITERATION'
    ? '工作日口径，含缺陷修复工时'
    : '工作日口径，聚焦研究任务与实验消耗';

  async function loadSession() {
    const [sessionResponse, actorResponse] = await Promise.all([
      fetchSessionMe(actorId),
      fetchSessionActors()
    ]);
    setSessionUser(sessionResponse);
    setActors(actorResponse);
  }

  return (
    <Layout className="app-shell">
      <Content className="app-content">
        <section className="masthead panel-card">
          <div className="masthead-copy">
            <span className="eyebrow">Projectman / Delivery Observatory</span>
            <Title level={1}>研发工时与交付观测台</Title>
            <Paragraph>
              把“需求流转、燃尽、延期、团队负载、提醒、导入”放到一个可切换的统一工作台里。当前界面既能看交付状态，也能直接配置提醒规则和执行导入。
            </Paragraph>
            <div className="masthead-tags">
              <Tag color="geekblue">免日填报</Tag>
              <Tag color="orange">延期说明强制</Tag>
              <Tag color="green">团队负载可观测</Tag>
              <Tag color="purple">导入适配扩展</Tag>
            </div>
          </div>

          <div className="masthead-metrics">
            {dashboardMetrics.map((metric) => (
              <div key={metric.label} className="metric-tile">
                <span className="metric-icon">{metric.icon}</span>
                <Text type="secondary">{metric.label}</Text>
                <strong>{metric.value}</strong>
                <Paragraph style={{ margin: 0 }}>{metric.hint}</Paragraph>
              </div>
            ))}
          </div>
        </section>

        <Card className="panel-card filter-toolbar" styles={{ body: { padding: 18 } }}>
          <div className="filter-toolbar-head">
            <div>
              <Title level={4} style={{ margin: 0 }}>
                工作区切换
              </Title>
              <Paragraph type="secondary" style={{ margin: '4px 0 0' }}>
                根据当前阶段在“交付观测台 / 提醒配置 / 导入中心”之间切换。
              </Paragraph>
            </div>
            <Button type="default" icon={<FilterOutlined />}>
              {isPending ? '正在切换视图...' : '当前维度已收敛'}
            </Button>
          </div>

          <div className="workspace-switch">
            <Select
              style={{ minWidth: 320, marginBottom: 16 }}
              value={actorId}
              options={actors.map((actor) => ({
                label: `${actor.displayName} / ${actor.roles}`,
                value: actor.userId
              }))}
              onChange={setActorId}
              placeholder="切换当前操作者"
            />
          </div>

          <div className="workspace-switch">
            <Segmented
              block
              value={workspaceMode}
              options={visibleWorkspaceOptions}
              onChange={(value) => setWorkspaceMode(value as 'DASHBOARD' | 'MANAGEMENT' | 'REQUIREMENTS' | 'TASKS' | 'NOTIFICATIONS' | 'IMPORTS' | 'AUDIT')}
            />
          </div>

          {workspaceMode === 'DASHBOARD' ? (
            <div className="filter-grid">
              <div className="filter-item">
                <span>需求类型</span>
                <Segmented
                  block
                  options={scopeOptions}
                  value={scope}
                  onChange={(value) => {
                    startTransition(() => {
                      const nextScope = value as ScopeType;
                      setScope(nextScope);
                      setSelectedRequirementId(requirementOptions[nextScope][0].value);
                      setTeam(nextScope === 'ITERATION' ? 'phoenix-core' : 'ai-lab');
                    });
                  }}
                />
              </div>

              <div className="filter-item">
                <span>观测团队</span>
                <Select
                  value={team}
                  options={teamOptions}
                  onChange={(value) => startTransition(() => setTeam(value))}
                  suffixIcon={<TeamOutlined />}
                />
              </div>

              <div className="filter-item">
                <span>核心需求</span>
                <Select
                  value={selectedRequirementId}
                  options={currentRequirementOptions}
                  onChange={(value) => startTransition(() => setSelectedRequirementId(value))}
                  suffixIcon={<RiseOutlined />}
                />
              </div>

              <div className="filter-item">
                <span>状态提示</span>
                <Alert
                  type={scope === 'ITERATION' ? 'warning' : 'info'}
                  showIcon
                  message={scope === 'ITERATION' ? '发布窗口前仍有 1 个高风险缺陷修复任务' : '研究阶段的主要风险在压测扩样'}
                />
              </div>
            </div>
          ) : (
            <Alert
              type="info"
              showIcon
              message={workspaceMode === 'MANAGEMENT'
                ? '当前工作区聚焦团队、项目/迭代和需求摘要管理。'
                : workspaceMode === 'REQUIREMENTS'
                  ? '当前工作区聚焦需求生命周期、关联任务和评论协同。'
                : workspaceMode === 'TASKS'
                  ? '当前工作区聚焦任务拆分、任务维护和开始/完成流转。'
                : workspaceMode === 'NOTIFICATIONS'
                  ? '当前工作区聚焦提醒规则配置与命中预览。'
                  : workspaceMode === 'IMPORTS'
                    ? '当前工作区聚焦 Excel / Git 导入与禅道适配接口。'
                    : '当前工作区聚焦审计日志与报表导出。'}
            />
          )}
        </Card>

        {workspaceMode === 'DASHBOARD' ? (
          <>
            <Row gutter={[18, 18]} className="kpi-strip">
              <Col xs={24} sm={12} xl={6}>
                <Card className="mini-stat-card panel-card" styles={{ body: { padding: 18 } }}>
                  <Statistic title="燃尽完成率" value={scope === 'ITERATION' ? 86 : 85} suffix="%" />
                </Card>
              </Col>
              <Col xs={24} sm={12} xl={6}>
                <Card className="mini-stat-card panel-card" styles={{ body: { padding: 18 } }}>
                  <Statistic title="延期任务数" value={scope === 'ITERATION' ? 3 : 1} suffix="个" />
                </Card>
              </Col>
              <Col xs={24} sm={12} xl={6}>
                <Card className="mini-stat-card panel-card" styles={{ body: { padding: 18 } }}>
                  <Statistic title="团队平均负载" value={scope === 'ITERATION' ? 91 : 74} suffix="%" />
                </Card>
              </Col>
              <Col xs={24} sm={12} xl={6}>
                <Card className="mini-stat-card panel-card" styles={{ body: { padding: 18 } }}>
                  <Statistic title="空闲候选" value={scope === 'ITERATION' ? 2 : 2} suffix="人" />
                </Card>
              </Col>
            </Row>

            <Row gutter={[24, 24]}>
              <Col xs={24} xl={15}>
                <BurndownChartCard
                  title={burndownTitle}
                  subtitle={burndownSubtitle}
                  scopeType={scope}
                  request={(nextScope) => fetchBurndownReport(nextScope, actorId)}
                />
              </Col>
              <Col xs={24} xl={9}>
                <RequirementLifecycleView
                  request={(requirementId) => fetchRequirementLifecycle(requirementId, actorId)}
                  requirementId={selectedRequirementId}
                />
              </Col>
            </Row>

            <Row gutter={[24, 24]}>
              <Col xs={24} xl={10}>
                <TeamLoadPanel
                  scopeType={scope}
                  teamCode={team}
                  request={(nextScope, teamCode) => fetchTeamLoad(nextScope, teamCode, actorId)}
                />
              </Col>
              <Col xs={24} xl={14}>
                <Card className="panel-card delivery-brief-card" styles={{ body: { padding: 24 } }}>
                  <div className="panel-header">
                    <div>
                      <Title level={3} style={{ margin: 0 }}>
                        当前推进建议
                      </Title>
                      <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
                        结合燃尽和负载视角，给出当前阶段最值得关注的操作建议。
                      </Paragraph>
                    </div>
                    <Tag color={scope === 'ITERATION' ? 'volcano' : 'cyan'}>
                      {scope === 'ITERATION' ? '迭代发布视角' : '研究交付视角'}
                    </Tag>
                  </div>

                  <div className="brief-grid">
                    <div className="brief-card emphasis-card">
                      <span>建议一</span>
                      <strong>{scope === 'ITERATION' ? '优先拆掉 Ming 的跨项目冲突' : '优先完成压测样本扩容'}</strong>
                      <Paragraph>
                        {scope === 'ITERATION'
                          ? '当前单日 200% 负载会直接挤压发布前联调窗口，建议转移一个 Beacon 开发任务到空闲成员。'
                          : '研究结论已经接近收尾，但大样本压测仍是最终方案可信度的关键。'}
                      </Paragraph>
                    </div>

                    <div className="brief-card">
                      <span>建议二</span>
                      <strong>{scope === 'ITERATION' ? '把 UI / 产品前置投入下一迭代' : '尽快冻结研究结论模板'}</strong>
                      <Paragraph>
                        {scope === 'ITERATION'
                          ? 'Luna 和 Helen 的负载在未来 5 个工作日明显下降，可以提前进入下一迭代需求准备。'
                          : '结论沉淀环节若模板不先冻结，实验数据越多，后续汇总阻力越大。'}
                      </Paragraph>
                    </div>

                    <div className="brief-card">
                      <span>建议三</span>
                      <strong>{scope === 'ITERATION' ? '保留缺陷修复缓冲 8h' : '给研究负责人保留答辩窗口'}</strong>
                      <Paragraph>
                        {scope === 'ITERATION'
                          ? '当前剩余工时中，建议至少保留 8h 作为发布前缺陷修复缓冲，不建议全部压缩进开发完成率。'
                          : '研究输出往往低估表达和复核成本，建议给结论评审前额外留半天窗口。'}
                      </Paragraph>
                    </div>
                  </div>
                </Card>
              </Col>
            </Row>
          </>
        ) : null}

        {workspaceMode === 'MANAGEMENT' ? <ManagementWorkspace /> : null}
        {workspaceMode === 'REQUIREMENTS'
          ? <RequirementHub linkedRequirementId={selectedRequirementId} onRequirementChange={setSelectedRequirementId} />
          : null}
        {workspaceMode === 'TASKS'
          ? <TaskWorkspace linkedRequirementId={selectedRequirementId} onRequirementChange={setSelectedRequirementId} />
          : null}
        {workspaceMode === 'NOTIFICATIONS' ? <NotificationSettingsPanel actorId={actorId} sessionUser={sessionUser} /> : null}
        {workspaceMode === 'IMPORTS' ? <ImportCenterPanel actorId={actorId} sessionUser={sessionUser} /> : null}
        {workspaceMode === 'AUDIT' ? <AuditAndExportWorkspace actorId={actorId} actors={actors} sessionUser={sessionUser} /> : null}
      </Content>
    </Layout>
  );
}
