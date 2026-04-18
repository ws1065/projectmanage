import {
  Alert,
  Button,
  Card,
  Collapse,
  DatePicker,
  Drawer,
  Form,
  Input,
  InputNumber,
  List,
  Segmented,
  Select,
  Space,
  Table,
  Tag,
  Typography,
  message
} from 'antd';
import dayjs from 'dayjs';
import type { Dayjs } from 'dayjs';
import { useEffect, useMemo, useState } from 'react';
import {
  createIteration,
  createProject,
  createRequirement,
  createTeam,
  fetchProjectOverview,
  fetchRequirementSummaries,
  fetchTeamOverview,
  updateIteration,
  updateProject,
  updateRequirement,
  updateTeam
} from '../services/managementService';
import { fetchSessionActors, fetchSessionMe } from '../services/sessionService';
import type {
  IterationUpsertPayload,
  ProjectOverview,
  ProjectUpsertPayload,
  RequirementSummary,
  RequirementUpsertPayload,
  TeamOverview,
  TeamUpsertPayload
} from '../types/management';
import type { SessionActor, SessionUser } from '../types/session';

const { Paragraph, Text, Title } = Typography;
const { Search } = Input;

type TabKey = 'TEAMS' | 'PROJECTS' | 'REQUIREMENTS';
type DrawerMode = 'CREATE' | 'EDIT';

export function ManagementWorkspace() {
  const [tab, setTab] = useState<TabKey>('TEAMS');
  const [teams, setTeams] = useState<TeamOverview[]>([]);
  const [projects, setProjects] = useState<ProjectOverview[]>([]);
  const [requirements, setRequirements] = useState<RequirementSummary[]>([]);
  const [actors, setActors] = useState<SessionActor[]>([]);
  const [sessionUser, setSessionUser] = useState<SessionUser | null>(null);
  const [actorId, setActorId] = useState<number>(11);
  const [requirementType, setRequirementType] = useState<'ALL' | 'PRODUCT' | 'RESEARCH'>('ALL');
  const [keyword, setKeyword] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [teamDrawerOpen, setTeamDrawerOpen] = useState(false);
  const [projectDrawerOpen, setProjectDrawerOpen] = useState(false);
  const [iterationDrawerOpen, setIterationDrawerOpen] = useState(false);
  const [requirementDrawerOpen, setRequirementDrawerOpen] = useState(false);
  const [teamDrawerMode, setTeamDrawerMode] = useState<DrawerMode>('CREATE');
  const [projectDrawerMode, setProjectDrawerMode] = useState<DrawerMode>('CREATE');
  const [iterationDrawerMode, setIterationDrawerMode] = useState<DrawerMode>('CREATE');
  const [requirementDrawerMode, setRequirementDrawerMode] = useState<DrawerMode>('CREATE');
  const [editingTeamId, setEditingTeamId] = useState<number | null>(null);
  const [editingProjectId, setEditingProjectId] = useState<number | null>(null);
  const [editingIterationId, setEditingIterationId] = useState<number | null>(null);
  const [editingRequirementId, setEditingRequirementId] = useState<number | null>(null);
  const [teamForm] = Form.useForm<TeamUpsertPayload>();
  const [projectForm] = Form.useForm();
  const [iterationForm] = Form.useForm();
  const [requirementForm] = Form.useForm();
  const [saving, setSaving] = useState(false);
  const [apiMessage, contextHolder] = message.useMessage();

  useEffect(() => {
    void reload();
  }, [actorId]);

  useEffect(() => {
    void loadRequirements(requirementType === 'ALL' ? undefined : requirementType, keyword || undefined);
  }, [requirementType, keyword]);

  const activeTeamCount = useMemo(() => teams.length, [teams]);
  const activeProjectCount = useMemo(() => projects.length, [projects]);
  const requirementCount = useMemo(() => requirements.length, [requirements]);
  const actorOptions = useMemo(
    () => actors.map((actor) => ({
      label: `${actor.displayName} / ${actor.roles}`,
      value: actor.userId
    })),
    [actors]
  );
  const teamOptions = useMemo(
    () => teams.map((team) => ({ label: team.teamName, value: team.teamId })),
    [teams]
  );
  const actorSelectOptions = useMemo(
    () => actors.map((actor) => ({ label: actor.displayName, value: actor.userId })),
    [actors]
  );
  const projectOptions = useMemo(
    () => projects.map((project) => ({ label: project.projectName, value: project.projectId })),
    [projects]
  );
  const requirementProjectId = Form.useWatch('projectId', requirementForm);
  const requirementIterationOptions = useMemo(() => {
    const targetProject = projects.find((project) => project.projectId === requirementProjectId);
    return (targetProject?.iterations ?? []).map((iteration) => ({
      label: iteration.iterationName,
      value: iteration.iterationId
    }));
  }, [projects, requirementProjectId]);

  const canManageTeams = sessionUser?.permissions.includes('MANAGE_TEAMS') ?? false;
  const canManageProjects = sessionUser?.permissions.includes('MANAGE_PROJECTS') ?? false;
  const canManageIterations = sessionUser?.permissions.includes('MANAGE_ITERATIONS') ?? false;
  const canManageRequirements = sessionUser?.permissions.includes('MANAGE_REQUIREMENTS') ?? false;

  async function reload() {
    setLoading(true);
    setError(null);
    try {
      const [sessionResponse, actorResponse, teamResponse, projectResponse, requirementResponse] = await Promise.all([
        fetchSessionMe(actorId),
        fetchSessionActors(),
        fetchTeamOverview(actorId),
        fetchProjectOverview(actorId),
        fetchRequirementSummaries(undefined, undefined, actorId)
      ]);
      setSessionUser(sessionResponse);
      setActors(actorResponse);
      setTeams(teamResponse);
      setProjects(projectResponse);
      setRequirements(requirementResponse);
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : '管理工作区加载失败');
    } finally {
      setLoading(false);
    }
  }

  async function loadRequirements(nextRequirementType?: string, nextKeyword?: string) {
    try {
      const requirementResponse = await fetchRequirementSummaries(nextRequirementType, nextKeyword, actorId);
      setRequirements(requirementResponse);
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : '需求列表加载失败');
    }
  }

  function openTeamDrawer(mode: DrawerMode, team?: TeamOverview) {
    setTeamDrawerMode(mode);
    setEditingTeamId(team?.teamId ?? null);
    setTeamDrawerOpen(true);
    teamForm.setFieldsValue(team ? {
      teamCode: team.teamCode,
      teamName: team.teamName,
      description: team.description
    } : {
      teamCode: '',
      teamName: '',
      description: ''
    });
  }

  function openProjectDrawer(mode: DrawerMode, project?: ProjectOverview) {
    setProjectDrawerMode(mode);
    setEditingProjectId(project?.projectId ?? null);
    setProjectDrawerOpen(true);
    projectForm.setFieldsValue(project ? {
      projectCode: project.projectCode,
      projectName: project.projectName,
      teamId: teamOptions.find((option) => option.label === project.teamName)?.value,
      ownerUserId: actors.find((actor) => actor.displayName === project.owner)?.userId,
      projectType: project.projectType,
      status: project.status,
      description: '',
      plannedStartDate: project.iterations[0]?.plannedStartDate ? dayjs(project.iterations[0].plannedStartDate, 'YYYY-MM-DD') : undefined,
      plannedEndDate: project.iterations[0]?.plannedEndDate ? dayjs(project.iterations[0].plannedEndDate, 'YYYY-MM-DD') : undefined
    } : {
      projectCode: '',
      projectName: '',
      teamId: teamOptions[0]?.value,
      ownerUserId: actorId,
      projectType: 'PRODUCT',
      status: 'ACTIVE',
      description: '',
      plannedStartDate: dayjs(),
      plannedEndDate: dayjs().add(14, 'day')
    });
  }

  function openIterationDrawer(mode: DrawerMode, projectId?: number, iteration?: ProjectOverview['iterations'][number]) {
    setIterationDrawerMode(mode);
    setEditingIterationId(iteration?.iterationId ?? null);
    setIterationDrawerOpen(true);
    iterationForm.setFieldsValue(iteration ? {
      projectId,
      iterationCode: iteration.iterationCode,
      iterationName: iteration.iterationName,
      iterationType: iteration.iterationType,
      status: iteration.status,
      ownerUserId: actorId,
      plannedStartDate: iteration.plannedStartDate ? dayjs(iteration.plannedStartDate, 'YYYY-MM-DD') : undefined,
      plannedEndDate: iteration.plannedEndDate ? dayjs(iteration.plannedEndDate, 'YYYY-MM-DD') : undefined,
      description: ''
    } : {
      projectId: projectId ?? projectOptions[0]?.value,
      iterationCode: '',
      iterationName: '',
      iterationType: 'ITERATION',
      status: 'PLANNED',
      ownerUserId: actorId,
      plannedStartDate: dayjs(),
      plannedEndDate: dayjs().add(7, 'day'),
      description: ''
    });
  }

  function openRequirementDrawer(mode: DrawerMode, requirement?: RequirementSummary) {
    setRequirementDrawerMode(mode);
    setEditingRequirementId(requirement?.requirementId ?? null);
    setRequirementDrawerOpen(true);
    const targetProject = projects.find((project) => project.projectName === requirement?.projectName);
    const targetIteration = targetProject?.iterations.find((iteration) => iteration.iterationName === requirement?.iterationName);
    requirementForm.setFieldsValue(requirement ? {
      projectId: targetProject?.projectId,
      iterationId: targetIteration?.iterationId,
      requirementType: requirement.requirementType,
      title: requirement.title,
      description: '',
      ownerUserId: actors.find((actor) => actor.displayName === requirement.owner)?.userId,
      currentPhase: requirement.currentPhase,
      status: requirement.status,
      priority: 2,
      plannedStartTime: requirement.plannedEndTime ? dayjs(requirement.plannedEndTime).subtract(2, 'day') : dayjs(),
      plannedEndTime: requirement.plannedEndTime ? dayjs(requirement.plannedEndTime) : undefined
    } : {
      projectId: projectOptions[0]?.value,
      iterationId: projects[0]?.iterations[0]?.iterationId,
      requirementType: 'PRODUCT',
      title: '',
      description: '',
      ownerUserId: actorId,
      currentPhase: 'CREATED',
      status: 'CREATED',
      priority: 2,
      plannedStartTime: dayjs(),
      plannedEndTime: dayjs().add(3, 'day')
    });
  }

  async function submitTeam(values: TeamUpsertPayload) {
    setSaving(true);
    try {
      if (teamDrawerMode === 'CREATE') {
        await createTeam(values, actorId);
      } else if (editingTeamId) {
        await updateTeam(editingTeamId, values, actorId);
      }
      apiMessage.success(teamDrawerMode === 'CREATE' ? '团队已创建' : '团队已更新');
      setTeamDrawerOpen(false);
      await reload();
    } catch (requestError) {
      apiMessage.error(requestError instanceof Error ? requestError.message : '团队保存失败');
    } finally {
      setSaving(false);
    }
  }

  async function submitProject(values: {
    projectCode: string;
    projectName: string;
    teamId: number;
    ownerUserId?: number;
    projectType: string;
    status: string;
    description?: string;
    plannedStartDate: Dayjs;
    plannedEndDate: Dayjs;
  }) {
    setSaving(true);
    try {
      const payload: ProjectUpsertPayload = {
        ...values,
        plannedStartDate: formatDate(values.plannedStartDate),
        plannedEndDate: formatDate(values.plannedEndDate)
      };
      if (projectDrawerMode === 'CREATE') {
        await createProject(payload, actorId);
      } else if (editingProjectId) {
        await updateProject(editingProjectId, payload, actorId);
      }
      apiMessage.success(projectDrawerMode === 'CREATE' ? '项目已创建' : '项目已更新');
      setProjectDrawerOpen(false);
      await reload();
    } catch (requestError) {
      apiMessage.error(requestError instanceof Error ? requestError.message : '项目保存失败');
    } finally {
      setSaving(false);
    }
  }

  async function submitIteration(values: {
    projectId: number;
    iterationCode: string;
    iterationName: string;
    iterationType: string;
    status: string;
    ownerUserId?: number;
    plannedStartDate: Dayjs;
    plannedEndDate: Dayjs;
    description?: string;
  }) {
    setSaving(true);
    try {
      const payload: IterationUpsertPayload = {
        ...values,
        plannedStartDate: formatDate(values.plannedStartDate),
        plannedEndDate: formatDate(values.plannedEndDate)
      };
      if (iterationDrawerMode === 'CREATE') {
        await createIteration(payload, actorId);
      } else if (editingIterationId) {
        await updateIteration(editingIterationId, payload, actorId);
      }
      apiMessage.success(iterationDrawerMode === 'CREATE' ? '周期已创建' : '周期已更新');
      setIterationDrawerOpen(false);
      await reload();
    } catch (requestError) {
      apiMessage.error(requestError instanceof Error ? requestError.message : '周期保存失败');
    } finally {
      setSaving(false);
    }
  }

  async function submitRequirement(values: {
    projectId: number;
    iterationId: number;
    requirementType: string;
    title: string;
    description?: string;
    ownerUserId?: number;
    currentPhase: string;
    status: string;
    priority: number;
    plannedStartTime: Dayjs;
    plannedEndTime: Dayjs;
  }) {
    setSaving(true);
    try {
      const payload: RequirementUpsertPayload = {
        ...values,
        plannedStartTime: formatDateTime(values.plannedStartTime),
        plannedEndTime: formatDateTime(values.plannedEndTime)
      };
      if (requirementDrawerMode === 'CREATE') {
        await createRequirement(payload, actorId);
      } else if (editingRequirementId) {
        await updateRequirement(editingRequirementId, payload, actorId);
      }
      apiMessage.success(requirementDrawerMode === 'CREATE' ? '需求已创建' : '需求已更新');
      setRequirementDrawerOpen(false);
      await reload();
    } catch (requestError) {
      apiMessage.error(requestError instanceof Error ? requestError.message : '需求保存失败');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="workspace-stack">
      {contextHolder}
      <div className="workspace-head">
        <div>
          <Title level={2} style={{ margin: 0 }}>
            基础管理工作区
          </Title>
          <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
            在这里查看并维护团队成员、项目与迭代，以及需求摘要列表。
          </Paragraph>
        </div>
        <Space wrap align="start">
          <Select
            style={{ minWidth: 280 }}
            value={actorId}
            options={actorOptions}
            onChange={setActorId}
          />
          <Space wrap>
            <Tag color="blue">团队 {activeTeamCount}</Tag>
            <Tag color="purple">项目 {activeProjectCount}</Tag>
            <Tag color="gold">需求 {requirementCount}</Tag>
          </Space>
        </Space>
      </div>

      {sessionUser ? (
        <Alert
          type="info"
          showIcon
          message={`当前操作者：${sessionUser.displayName} / ${sessionUser.roles}`}
          description={`当前权限：${sessionUser.permissions.join('、')}`}
        />
      ) : null}

      <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
        <div className="panel-header">
          <div>
            <Title level={4} style={{ margin: 0 }}>
              管理视图切换
            </Title>
            <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
              当前提供团队、项目 / 迭代、需求的新增与编辑能力。
            </Paragraph>
          </div>
          <Space wrap>
            <Segmented
              value={tab}
              onChange={(value) => setTab(value as TabKey)}
              options={[
                { label: '团队', value: 'TEAMS' },
                { label: '项目 / 迭代', value: 'PROJECTS' },
                { label: '需求列表', value: 'REQUIREMENTS' }
              ]}
            />
            {tab === 'TEAMS' && canManageTeams ? <Button type="primary" onClick={() => openTeamDrawer('CREATE')}>新建团队</Button> : null}
            {tab === 'PROJECTS' && canManageProjects ? <Button type="primary" onClick={() => openProjectDrawer('CREATE')}>新建项目</Button> : null}
            {tab === 'REQUIREMENTS' && canManageRequirements ? <Button type="primary" onClick={() => openRequirementDrawer('CREATE')}>新建需求</Button> : null}
          </Space>
        </div>

        {error ? <Alert type="error" showIcon message={error} style={{ marginTop: 16 }} /> : null}

        {tab === 'TEAMS' ? (
          <div className="workspace-grid">
            {teams.map((team) => (
              <Card key={team.teamId} className="panel-card" styles={{ body: { padding: 20 } }}>
                <Space direction="vertical" size={16} style={{ width: '100%' }}>
                  <div className="panel-header">
                    <div>
                      <Title level={4} style={{ margin: 0 }}>
                        {team.teamName}
                      </Title>
                      <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                        {team.teamCode} / {team.description || '暂无说明'}
                      </Paragraph>
                    </div>
                    <Space wrap>
                      <Tag color="blue">成员 {team.memberCount}</Tag>
                      <Tag color="geekblue">项目 {team.activeProjectCount}</Tag>
                      {canManageTeams ? <Button size="small" onClick={() => openTeamDrawer('EDIT', team)}>编辑</Button> : null}
                    </Space>
                  </div>

                  <List
                    split={false}
                    dataSource={team.members}
                    renderItem={(member) => (
                      <List.Item className="config-list-item">
                        <div>
                          <strong>{member.displayName}</strong>
                          <Paragraph type="secondary" style={{ margin: '4px 0 0' }}>
                            {member.email || '未配置邮箱'}
                          </Paragraph>
                        </div>
                        <Tag>{member.roles}</Tag>
                      </List.Item>
                    )}
                  />
                </Space>
              </Card>
            ))}
          </div>
        ) : null}

        {tab === 'PROJECTS' ? (
          <Collapse
            ghost
            items={projects.map((project) => ({
              key: String(project.projectId),
              label: (
                <div className="panel-header" style={{ width: '100%' }}>
                  <div>
                    <Text strong>{project.projectName}</Text>
                    <Paragraph type="secondary" style={{ margin: '4px 0 0' }}>
                      {project.projectCode} / {project.teamName} / 负责人 {project.owner}
                    </Paragraph>
                  </div>
                  <Space wrap onClick={(event) => event.stopPropagation()}>
                    <Tag>{project.projectType}</Tag>
                    <Tag color="blue">需求 {project.requirementCount}</Tag>
                    {canManageProjects ? <Button size="small" onClick={() => openProjectDrawer('EDIT', project)}>编辑项目</Button> : null}
                    {canManageIterations ? <Button size="small" onClick={() => openIterationDrawer('CREATE', project.projectId)}>新建周期</Button> : null}
                  </Space>
                </div>
              ),
              children: (
                <Table
                  rowKey={(iteration) => iteration.iterationId}
                  pagination={false}
                  columns={[
                    { title: '周期', dataIndex: 'iterationName' },
                    { title: '类型', dataIndex: 'iterationType', width: 120 },
                    { title: '状态', dataIndex: 'status', width: 120 },
                    { title: '开始', dataIndex: 'plannedStartDate', width: 140 },
                    { title: '结束', dataIndex: 'plannedEndDate', width: 140 },
                    {
                      title: '操作',
                      width: 120,
                      render: (_, iteration) => canManageIterations
                        ? <Button size="small" onClick={() => openIterationDrawer('EDIT', project.projectId, iteration)}>编辑</Button>
                        : null
                    }
                  ]}
                  dataSource={project.iterations}
                />
              )
            }))}
          />
        ) : null}

        {tab === 'REQUIREMENTS' ? (
          <Space direction="vertical" size={18} style={{ width: '100%' }}>
            <div className="filter-grid">
              <div className="filter-item">
                <span>需求类型</span>
                <Segmented
                  value={requirementType}
                  options={[
                    { label: '全部', value: 'ALL' },
                    { label: '产品迭代', value: 'PRODUCT' },
                    { label: '技术研究', value: 'RESEARCH' }
                  ]}
                  onChange={(value) => setRequirementType(value as 'ALL' | 'PRODUCT' | 'RESEARCH')}
                />
              </div>
              <div className="filter-item">
                <span>关键词</span>
                <Search placeholder="搜索需求标题或编号" allowClear onSearch={setKeyword} onChange={(event) => setKeyword(event.target.value)} />
              </div>
            </div>

            <Table
              rowKey={(row) => row.requirementId}
              pagination={{ pageSize: 8 }}
              columns={[
                { title: '编号', dataIndex: 'requirementNo', width: 150 },
                { title: '标题', dataIndex: 'title' },
                { title: '类型', dataIndex: 'requirementType', width: 120 },
                { title: '阶段', dataIndex: 'currentPhase', width: 140 },
                { title: '状态', dataIndex: 'status', width: 140 },
                { title: '项目 / 周期', render: (_, row) => `${row.projectName} / ${row.iterationName}` },
                { title: '负责人', dataIndex: 'owner', width: 110 },
                { title: '预估 / 实际', render: (_, row) => `${row.estimatedHours}h / ${row.actualHours}h`, width: 130 },
                {
                  title: '延期',
                  dataIndex: 'delayedTaskCount',
                  width: 90,
                  render: (value: number) => <Tag color={value > 0 ? 'error' : 'default'}>{value}</Tag>
                },
                { title: '截止时间', dataIndex: 'plannedEndTime', width: 170 },
                {
                  title: '操作',
                  width: 120,
                  render: (_, row) => canManageRequirements
                    ? <Button size="small" onClick={() => openRequirementDrawer('EDIT', row)}>编辑</Button>
                    : null
                }
              ]}
              dataSource={requirements}
            />
          </Space>
        ) : null}
      </Card>

      <Drawer
        title={teamDrawerMode === 'CREATE' ? '新建团队' : '编辑团队'}
        width={460}
        open={teamDrawerOpen}
        onClose={() => setTeamDrawerOpen(false)}
        extra={<Button type="primary" loading={saving} onClick={() => teamForm.submit()}>保存</Button>}
      >
        <Form form={teamForm} layout="vertical" onFinish={(values) => void submitTeam(values)}>
          <Form.Item label="团队编码" name="teamCode" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="团队名称" name="teamName" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="说明" name="description">
            <Input.TextArea rows={4} />
          </Form.Item>
        </Form>
      </Drawer>

      <Drawer
        title={projectDrawerMode === 'CREATE' ? '新建项目' : '编辑项目'}
        width={520}
        open={projectDrawerOpen}
        onClose={() => setProjectDrawerOpen(false)}
        extra={<Button type="primary" loading={saving} onClick={() => projectForm.submit()}>保存</Button>}
      >
        <Form form={projectForm} layout="vertical" onFinish={(values) => void submitProject(values)}>
          <Form.Item label="项目编码" name="projectCode" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="项目名称" name="projectName" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="所属团队" name="teamId" rules={[{ required: true }]}>
            <Select options={teamOptions} />
          </Form.Item>
          <Form.Item label="负责人" name="ownerUserId">
            <Select options={actorSelectOptions} />
          </Form.Item>
          <Form.Item label="项目类型" name="projectType" rules={[{ required: true }]}>
            <Select options={[{ label: '产品', value: 'PRODUCT' }, { label: '研究', value: 'RESEARCH' }]} />
          </Form.Item>
          <Form.Item label="状态" name="status" rules={[{ required: true }]}>
            <Select options={[{ label: 'ACTIVE', value: 'ACTIVE' }, { label: 'PAUSED', value: 'PAUSED' }, { label: 'DONE', value: 'DONE' }]} />
          </Form.Item>
          <Form.Item label="计划开始" name="plannedStartDate" rules={[{ required: true }]}>
            <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
          </Form.Item>
          <Form.Item label="计划结束" name="plannedEndDate" rules={[{ required: true }]}>
            <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
          </Form.Item>
          <Form.Item label="说明" name="description">
            <Input.TextArea rows={4} />
          </Form.Item>
        </Form>
      </Drawer>

      <Drawer
        title={iterationDrawerMode === 'CREATE' ? '新建周期' : '编辑周期'}
        width={520}
        open={iterationDrawerOpen}
        onClose={() => setIterationDrawerOpen(false)}
        extra={<Button type="primary" loading={saving} onClick={() => iterationForm.submit()}>保存</Button>}
      >
        <Form form={iterationForm} layout="vertical" onFinish={(values) => void submitIteration(values)}>
          <Form.Item label="所属项目" name="projectId" rules={[{ required: true }]}>
            <Select options={projectOptions} />
          </Form.Item>
          <Form.Item label="周期编码" name="iterationCode" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="周期名称" name="iterationName" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="周期类型" name="iterationType" rules={[{ required: true }]}>
            <Select options={[{ label: '迭代', value: 'ITERATION' }, { label: '研究', value: 'RESEARCH' }]} />
          </Form.Item>
          <Form.Item label="状态" name="status" rules={[{ required: true }]}>
            <Select options={[{ label: 'PLANNED', value: 'PLANNED' }, { label: 'IN_PROGRESS', value: 'IN_PROGRESS' }, { label: 'DONE', value: 'DONE' }]} />
          </Form.Item>
          <Form.Item label="负责人" name="ownerUserId">
            <Select options={actorSelectOptions} />
          </Form.Item>
          <Form.Item label="计划开始" name="plannedStartDate" rules={[{ required: true }]}>
            <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
          </Form.Item>
          <Form.Item label="计划结束" name="plannedEndDate" rules={[{ required: true }]}>
            <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
          </Form.Item>
          <Form.Item label="说明" name="description">
            <Input.TextArea rows={4} />
          </Form.Item>
        </Form>
      </Drawer>

      <Drawer
        title={requirementDrawerMode === 'CREATE' ? '新建需求' : '编辑需求'}
        width={560}
        open={requirementDrawerOpen}
        onClose={() => setRequirementDrawerOpen(false)}
        extra={<Button type="primary" loading={saving} onClick={() => requirementForm.submit()}>保存</Button>}
      >
        <Form form={requirementForm} layout="vertical" onFinish={(values) => void submitRequirement(values)}>
          <Form.Item label="所属项目" name="projectId" rules={[{ required: true }]}>
            <Select options={projectOptions} />
          </Form.Item>
          <Form.Item label="所属周期" name="iterationId" rules={[{ required: true }]}>
            <Select options={requirementIterationOptions} />
          </Form.Item>
          <Form.Item label="需求类型" name="requirementType" rules={[{ required: true }]}>
            <Select options={[{ label: '产品迭代', value: 'PRODUCT' }, { label: '技术研究', value: 'RESEARCH' }]} />
          </Form.Item>
          <Form.Item label="标题" name="title" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="负责人" name="ownerUserId">
            <Select options={actorSelectOptions} />
          </Form.Item>
          <Form.Item label="阶段" name="currentPhase" rules={[{ required: true }]}>
            <Select
              options={[
                { label: 'CREATED', value: 'CREATED' },
                { label: '设计中', value: '设计中' },
                { label: '开发执行', value: '开发执行' },
                { label: '测试执行', value: '测试执行' },
                { label: '结论沉淀', value: '结论沉淀' }
              ]}
            />
          </Form.Item>
          <Form.Item label="状态" name="status" rules={[{ required: true }]}>
            <Select
              options={[
                { label: 'CREATED', value: 'CREATED' },
                { label: 'IN_PROGRESS', value: 'IN_PROGRESS' },
                { label: 'DONE', value: 'DONE' }
              ]}
            />
          </Form.Item>
          <Form.Item label="优先级" name="priority" rules={[{ required: true }]}>
            <InputNumber min={1} max={5} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item label="计划开始" name="plannedStartTime" rules={[{ required: true }]}>
            <DatePicker style={{ width: '100%' }} showTime format="YYYY-MM-DD HH:mm:ss" />
          </Form.Item>
          <Form.Item label="计划结束" name="plannedEndTime" rules={[{ required: true }]}>
            <DatePicker style={{ width: '100%' }} showTime format="YYYY-MM-DD HH:mm:ss" />
          </Form.Item>
          <Form.Item label="说明" name="description">
            <Input.TextArea rows={4} />
          </Form.Item>
        </Form>
      </Drawer>
    </div>
  );
}

function formatDate(value: Dayjs | null | undefined) {
  return (value ?? dayjs()).format('YYYY-MM-DD');
}

function formatDateTime(value: Dayjs | null | undefined) {
  return (value ?? dayjs()).format('YYYY-MM-DD HH:mm:ss');
}
