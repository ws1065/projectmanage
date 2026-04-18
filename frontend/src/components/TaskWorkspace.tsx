import {
  Alert,
  Button,
  Card,
  DatePicker,
  Drawer,
  Form,
  Input,
  InputNumber,
  Modal,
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
import { fetchRequirementSummaries } from '../services/managementService';
import { fetchSessionActors, fetchSessionMe } from '../services/sessionService';
import { completeTask, createTask, fetchTasks, startTask, updateTask } from '../services/taskService';
import type { RequirementSummary } from '../types/management';
import type { SessionActor, SessionUser } from '../types/session';
import type { TaskCompletePayload, TaskSummary, TaskUpsertPayload } from '../types/task';

const { Paragraph, Text, Title } = Typography;
const { Search } = Input;

type DrawerMode = 'CREATE' | 'EDIT';

const QUICK_TEMPLATES = [
  { label: '开发拆分', taskType: 'DEV_TASK', phase: '开发执行', estimatedHours: 8, title: '开发功能点' },
  { label: '测试拆分', taskType: 'TEST_EXECUTE', phase: '测试执行', estimatedHours: 6, title: '测试验证点' },
  { label: '缺陷修复', taskType: 'BUG_FIX', phase: '缺陷修复', estimatedHours: 4, title: '缺陷修复任务' },
  { label: '研究任务', taskType: 'RESEARCH_TASK', phase: '实验验证', estimatedHours: 8, title: '研究实验任务' }
];

export function TaskWorkspace({
  linkedRequirementId,
  onRequirementChange
}: {
  linkedRequirementId?: number;
  onRequirementChange?: (requirementId: number) => void;
}) {
  const [tasks, setTasks] = useState<TaskSummary[]>([]);
  const [requirements, setRequirements] = useState<RequirementSummary[]>([]);
  const [actors, setActors] = useState<SessionActor[]>([]);
  const [sessionUser, setSessionUser] = useState<SessionUser | null>(null);
  const [actorId, setActorId] = useState<number>(11);
  const [requirementId, setRequirementId] = useState<number | undefined>();
  const [status, setStatus] = useState<string | undefined>();
  const [keyword, setKeyword] = useState('');
  const [loading, setLoading] = useState(true);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [drawerMode, setDrawerMode] = useState<DrawerMode>('CREATE');
  const [editingTaskId, setEditingTaskId] = useState<number | null>(null);
  const [saving, setSaving] = useState(false);
  const [completingTask, setCompletingTask] = useState<TaskSummary | null>(null);
  const [taskForm] = Form.useForm();
  const [completeForm] = Form.useForm();
  const [apiMessage, contextHolder] = message.useMessage();

  useEffect(() => {
    void reload();
  }, [actorId]);

  useEffect(() => {
    void loadTasks();
  }, [requirementId, status, keyword]);

  useEffect(() => {
    if (linkedRequirementId) {
      setRequirementId(linkedRequirementId);
    }
  }, [linkedRequirementId]);

  const canManageTasks = sessionUser?.permissions.includes('MANAGE_TASKS') ?? false;
  const actorOptions = useMemo(
    () => actors.map((actor) => ({ label: `${actor.displayName} / ${actor.roles}`, value: actor.userId })),
    [actors]
  );
  const requirementOptions = useMemo(
    () => requirements.map((requirement) => ({ label: `${requirement.requirementNo} / ${requirement.title}`, value: requirement.requirementId })),
    [requirements]
  );
  const actorSelectOptions = useMemo(
    () => actors.map((actor) => ({ label: actor.displayName, value: actor.userId })),
    [actors]
  );

  async function reload() {
    setLoading(true);
    try {
      const [sessionResponse, actorResponse, requirementResponse] = await Promise.all([
        fetchSessionMe(actorId),
        fetchSessionActors(),
        fetchRequirementSummaries(undefined, undefined, actorId)
      ]);
      setSessionUser(sessionResponse);
      setActors(actorResponse);
      setRequirements(requirementResponse);
      await loadTasks();
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '任务工作区加载失败');
    } finally {
      setLoading(false);
    }
  }

  async function loadTasks() {
    try {
      const taskResponse = await fetchTasks({
        requirementId,
        assigneeUserId: undefined,
        status,
        keyword: keyword || undefined
      }, actorId);
      setTasks(taskResponse);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '任务列表加载失败');
    }
  }

  function openDrawer(mode: DrawerMode, task?: TaskSummary) {
    setDrawerMode(mode);
    setEditingTaskId(task?.taskId ?? null);
    setDrawerOpen(true);
    taskForm.setFieldsValue(task ? {
      requirementId: task.requirementId,
      title: task.title,
      description: '',
      taskType: task.taskType,
      phase: task.phase,
      priority: task.priority,
      assigneeUserId: actors.find((actor) => actor.displayName === task.assignee)?.userId,
      reviewerUserId: undefined,
      estimatedHours: task.estimatedHours,
      plannedStartTime: task.plannedStartTime ? dayjs(task.plannedStartTime) : dayjs(),
      plannedEndTime: task.plannedEndTime ? dayjs(task.plannedEndTime) : dayjs().add(1, 'day')
    } : {
      requirementId: requirementId ?? requirements[0]?.requirementId,
      title: '',
      description: '',
      taskType: 'DEV_TASK',
      phase: '开发执行',
      priority: 2,
      assigneeUserId: actorId,
      reviewerUserId: undefined,
      estimatedHours: 4,
      plannedStartTime: dayjs(),
      plannedEndTime: dayjs().add(1, 'day')
    });
  }

  function applyTemplate(template: typeof QUICK_TEMPLATES[number]) {
    openDrawer('CREATE');
    taskForm.setFieldsValue({
      requirementId: requirementId ?? linkedRequirementId ?? requirements[0]?.requirementId,
      title: template.title,
      taskType: template.taskType,
      phase: template.phase,
      estimatedHours: template.estimatedHours
    });
  }

  async function submitTask(values: {
    requirementId: number;
    title: string;
    description?: string;
    taskType: string;
    phase: string;
    priority: number;
    assigneeUserId: number;
    reviewerUserId?: number;
    estimatedHours: number;
    plannedStartTime: Dayjs;
    plannedEndTime: Dayjs;
  }) {
    setSaving(true);
    try {
      const payload: TaskUpsertPayload = {
        ...values,
        plannedStartTime: values.plannedStartTime.format('YYYY-MM-DD HH:mm:ss'),
        plannedEndTime: values.plannedEndTime.format('YYYY-MM-DD HH:mm:ss')
      };
      if (drawerMode === 'CREATE') {
        await createTask(payload, actorId);
      } else if (editingTaskId) {
        await updateTask(editingTaskId, payload, actorId);
      }
      apiMessage.success(drawerMode === 'CREATE' ? '任务已创建' : '任务已更新');
      setDrawerOpen(false);
      await reload();
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '任务保存失败');
    } finally {
      setSaving(false);
    }
  }

  async function handleStart(taskId: number) {
    try {
      await startTask(taskId, actorId);
      apiMessage.success('任务已开始');
      await loadTasks();
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '任务开始失败');
    }
  }

  function openCompleteModal(task: TaskSummary) {
    setCompletingTask(task);
    completeForm.setFieldsValue({
      actualHours: task.actualHours ?? task.estimatedHours,
      delayReason: task.delayReason ?? ''
    });
  }

  async function submitComplete() {
    const values = await completeForm.validateFields();
    const payload: TaskCompletePayload = {
      actualHours: values.actualHours,
      delayReason: values.delayReason
    };
    if (!completingTask) {
      return;
    }
    try {
      await completeTask(completingTask.taskId, actorId, payload);
      apiMessage.success('任务已完成');
      setCompletingTask(null);
      await loadTasks();
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '任务完成失败');
    }
  }

  return (
    <div className="workspace-stack">
      {contextHolder}
      <div className="workspace-head">
        <div>
          <Title level={2} style={{ margin: 0 }}>
            任务拆分与维护工作区
          </Title>
          <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
            支持任务列表、任务新增/编辑，以及开始/完成流转操作。
          </Paragraph>
        </div>
        <Space wrap align="start">
          <Select style={{ minWidth: 280 }} value={actorId} options={actorOptions} onChange={setActorId} />
          {canManageTasks ? <Button type="primary" onClick={() => openDrawer('CREATE')}>新建任务</Button> : null}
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
        <div className="filter-grid">
          <div className="filter-item">
            <span>需求</span>
            <Select
              allowClear
              value={requirementId}
              options={requirementOptions}
              onChange={(value) => {
                setRequirementId(value);
                if (value) {
                  onRequirementChange?.(value);
                }
              }}
              placeholder="选择需求"
            />
          </div>
          <div className="filter-item">
            <span>状态</span>
            <Segmented
              value={status ?? 'ALL'}
              options={[
                { label: '全部', value: 'ALL' },
                { label: '待开始', value: 'TODO' },
                { label: '进行中', value: 'IN_PROGRESS' },
                { label: '已完成', value: 'COMPLETED' }
              ]}
              onChange={(value: string) => setStatus(value === 'ALL' ? undefined : value)}
            />
          </div>
          <div className="filter-item">
            <span>关键词</span>
            <Search allowClear placeholder="搜索任务标题或需求标题" onSearch={setKeyword} onChange={(event) => setKeyword(event.target.value)} />
          </div>
        </div>

        {canManageTasks ? (
          <div style={{ marginTop: 20 }}>
            <Alert
              type="info"
              showIcon
              message="任务拆分建议控制在 3 个工作日内，可直接基于常用模板快速起草任务。"
              description={
                <Space wrap style={{ marginTop: 8 }}>
                  {QUICK_TEMPLATES.map((template) => (
                    <Button key={template.label} size="small" onClick={() => applyTemplate(template)}>
                      {template.label}
                    </Button>
                  ))}
                </Space>
              }
            />
          </div>
        ) : null}

        <Table
          rowKey={(row) => row.taskId}
          pagination={{ pageSize: 8 }}
          style={{ marginTop: 20 }}
          columns={[
            { title: '任务', dataIndex: 'title' },
            { title: '需求', dataIndex: 'requirementTitle' },
            { title: '类型', dataIndex: 'taskType', width: 120 },
            { title: '阶段', dataIndex: 'phase', width: 140 },
            {
              title: '状态',
              dataIndex: 'status',
              width: 120,
              render: (value: string, row) => <Tag color={row.overdueFlag ? 'error' : value === 'COMPLETED' ? 'success' : 'blue'}>{value}</Tag>
            },
            { title: '负责人', dataIndex: 'assignee', width: 120 },
            { title: '预估 / 实际', render: (_, row) => `${row.estimatedHours}h / ${row.actualHours ?? '-'}h`, width: 140 },
            { title: '计划结束', dataIndex: 'plannedEndTime', width: 170 },
            {
              title: '操作',
              width: 260,
              render: (_, row) => (
                <Space wrap>
                  {canManageTasks ? <Button size="small" onClick={() => openDrawer('EDIT', row)}>编辑</Button> : null}
                  {row.status !== 'IN_PROGRESS' && row.status !== 'COMPLETED'
                    ? <Button size="small" type="default" onClick={() => void handleStart(row.taskId)}>开始</Button>
                    : null}
                  {row.status === 'IN_PROGRESS'
                    ? <Button size="small" type="primary" onClick={() => openCompleteModal(row)}>完成</Button>
                    : null}
                </Space>
              )
            }
          ]}
          dataSource={tasks}
        />
      </Card>

      <Drawer
        title={drawerMode === 'CREATE' ? '新建任务' : '编辑任务'}
        width={560}
        open={drawerOpen}
        onClose={() => setDrawerOpen(false)}
        extra={<Button type="primary" loading={saving} onClick={() => taskForm.submit()}>保存</Button>}
      >
        <Form form={taskForm} layout="vertical" onFinish={(values) => void submitTask(values)}>
          <Form.Item label="所属需求" name="requirementId" rules={[{ required: true }]}>
            <Select options={requirementOptions} />
          </Form.Item>
          <Form.Item label="任务标题" name="title" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="任务类型" name="taskType" rules={[{ required: true }]}>
            <Select
              options={[
                { label: '开发任务', value: 'DEV_TASK' },
                { label: '测试执行', value: 'TEST_EXECUTE' },
                { label: '缺陷修复', value: 'BUG_FIX' },
                { label: '研究任务', value: 'RESEARCH_TASK' }
              ]}
            />
          </Form.Item>
          <Form.Item label="阶段" name="phase" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="优先级" name="priority" rules={[{ required: true }]}>
            <InputNumber min={1} max={5} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item label="负责人" name="assigneeUserId" rules={[{ required: true }]}>
            <Select options={actorSelectOptions} />
          </Form.Item>
          <Form.Item label="评审人" name="reviewerUserId">
            <Select allowClear options={actorSelectOptions} />
          </Form.Item>
          <Form.Item label="预估工时" name="estimatedHours" rules={[{ required: true }]}>
            <InputNumber min={1} max={24} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item label="计划开始" name="plannedStartTime" rules={[{ required: true }]}>
            <DatePicker style={{ width: '100%' }} showTime format="YYYY-MM-DD HH:mm:ss" />
          </Form.Item>
          <Form.Item label="计划结束" name="plannedEndTime" rules={[{ required: true }]}>
            <DatePicker style={{ width: '100%' }} showTime format="YYYY-MM-DD HH:mm:ss" />
          </Form.Item>
          <Form.Item label="描述" name="description">
            <Input.TextArea rows={4} />
          </Form.Item>
        </Form>
      </Drawer>

      <Modal
        title={completingTask ? `完成任务：${completingTask.title}` : '完成任务'}
        open={Boolean(completingTask)}
        onCancel={() => setCompletingTask(null)}
        onOk={() => void submitComplete()}
        okText="确认完成"
      >
        <Form form={completeForm} layout="vertical">
          <Form.Item label="实际工时" name="actualHours" rules={[{ required: true }]}>
            <InputNumber min={0.5} max={40} step={0.5} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            label="延期原因"
            name="delayReason"
            rules={completingTask?.overdueFlag ? [{ required: true, message: '逾期任务必须填写延期原因' }] : []}
          >
            <Input.TextArea rows={4} placeholder="若任务逾期，请填写延期原因" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}
