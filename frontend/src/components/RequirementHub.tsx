import {
  Alert,
  Button,
  Card,
  DatePicker,
  Drawer,
  Form,
  Input,
  InputNumber,
  List,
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
import { createComment } from '../services/commentService';
import { fetchRequirementSummaries } from '../services/managementService';
import { fetchRequirementLifecycle } from '../services/reportService';
import { fetchSessionActors, fetchSessionMe } from '../services/sessionService';
import { completeTask, createTask, fetchTasks, startTask, updateTask } from '../services/taskService';
import type { RequirementSummary } from '../types/management';
import type { SessionActor, SessionUser } from '../types/session';
import type { TaskCompletePayload, TaskSummary, TaskUpsertPayload } from '../types/task';
import { RequirementLifecycleView } from './RequirementLifecycleView';

const { Paragraph, Text, Title } = Typography;
const { Search, TextArea } = Input;

type TaskDrawerMode = 'CREATE' | 'EDIT';

export function RequirementHub({
  linkedRequirementId,
  onRequirementChange
}: {
  linkedRequirementId?: number;
  onRequirementChange?: (requirementId: number) => void;
}) {
  const [actorId, setActorId] = useState<number>(11);
  const [actors, setActors] = useState<SessionActor[]>([]);
  const [sessionUser, setSessionUser] = useState<SessionUser | null>(null);
  const [requirements, setRequirements] = useState<RequirementSummary[]>([]);
  const [selectedRequirementId, setSelectedRequirementId] = useState<number>(10101);
  const [keyword, setKeyword] = useState('');
  const [tasks, setTasks] = useState<TaskSummary[]>([]);
  const [taskStatus, setTaskStatus] = useState<string | undefined>();
  const [commentTarget, setCommentTarget] = useState<'REQUIREMENT' | 'TASK'>('REQUIREMENT');
  const [commentTaskId, setCommentTaskId] = useState<number | undefined>();
  const [commentContent, setCommentContent] = useState('');
  const [loading, setLoading] = useState(true);
  const [lifecycleVersion, setLifecycleVersion] = useState(0);
  const [completingTask, setCompletingTask] = useState<TaskSummary | null>(null);
  const [completeActualHours, setCompleteActualHours] = useState<number | null>(null);
  const [completeDelayReason, setCompleteDelayReason] = useState('');
  const [submittingComment, setSubmittingComment] = useState(false);
  const [taskDrawerOpen, setTaskDrawerOpen] = useState(false);
  const [taskDrawerMode, setTaskDrawerMode] = useState<TaskDrawerMode>('CREATE');
  const [editingTaskId, setEditingTaskId] = useState<number | null>(null);
  const [savingTask, setSavingTask] = useState(false);
  const [taskForm] = Form.useForm();
  const [apiMessage, contextHolder] = message.useMessage();

  useEffect(() => {
    void reload();
  }, [actorId]);

  useEffect(() => {
    void loadRequirements(keyword || undefined);
  }, [keyword]);

  useEffect(() => {
    void loadTasks();
  }, [selectedRequirementId, taskStatus]);

  useEffect(() => {
    if (linkedRequirementId) {
      setSelectedRequirementId(linkedRequirementId);
    }
  }, [linkedRequirementId]);

  const selectedRequirement = useMemo(
    () => requirements.find((item) => item.requirementId === selectedRequirementId) ?? null,
    [requirements, selectedRequirementId]
  );
  const actorOptions = useMemo(
    () => actors.map((actor) => ({ label: `${actor.displayName} / ${actor.roles}`, value: actor.userId })),
    [actors]
  );
  const taskOptions = useMemo(
    () => tasks.map((task) => ({ label: `${task.title} / ${task.assignee}`, value: task.taskId })),
    [tasks]
  );
  const actorSelectOptions = useMemo(
    () => actors.map((actor) => ({ label: actor.displayName, value: actor.userId })),
    [actors]
  );
  const canManageTasks = sessionUser?.permissions.includes('MANAGE_TASKS') ?? false;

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
      if (!requirementResponse.some((item) => item.requirementId === selectedRequirementId) && requirementResponse.length > 0) {
        setSelectedRequirementId(requirementResponse[0].requirementId);
      }
      await loadTasks();
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '需求协同工作区加载失败');
    } finally {
      setLoading(false);
    }
  }

  async function loadRequirements(nextKeyword?: string) {
    try {
      const data = await fetchRequirementSummaries(undefined, nextKeyword, actorId);
      setRequirements(data);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '需求列表加载失败');
    }
  }

  async function loadTasks() {
    try {
      const data = await fetchTasks({
        requirementId: selectedRequirementId,
        status: taskStatus,
        keyword: undefined
      }, actorId);
      setTasks(data);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '关联任务加载失败');
    }
  }

  async function handleStart(taskId: number) {
    try {
      await startTask(taskId, actorId);
      apiMessage.success('任务已开始');
      await loadTasks();
      setLifecycleVersion((value) => value + 1);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '任务开始失败');
    }
  }

  function openComplete(task: TaskSummary) {
    setCompletingTask(task);
    setCompleteActualHours(task.actualHours ?? task.estimatedHours);
    setCompleteDelayReason(task.delayReason ?? '');
  }

  async function handleComplete() {
    if (!completingTask) {
      return;
    }
    const payload: TaskCompletePayload = {
      actualHours: completeActualHours ?? undefined,
      delayReason: completeDelayReason || undefined
    };
    try {
      await completeTask(completingTask.taskId, actorId, payload);
      apiMessage.success('任务已完成');
      setCompletingTask(null);
      await loadTasks();
      setLifecycleVersion((value) => value + 1);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '任务完成失败');
    }
  }

  async function handleCommentSubmit() {
    if (!commentContent.trim()) {
      apiMessage.warning('请输入评论内容');
      return;
    }
    if (commentTarget === 'TASK' && !commentTaskId) {
      apiMessage.warning('请选择要评论的任务');
      return;
    }
    setSubmittingComment(true);
    try {
      await createComment(actorId, {
        entityType: commentTarget,
        entityId: commentTarget === 'REQUIREMENT' ? selectedRequirementId : (commentTaskId as number),
        content: commentContent.trim()
      });
      apiMessage.success('评论已提交');
      setCommentContent('');
      setCommentTaskId(undefined);
      setLifecycleVersion((value) => value + 1);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '评论提交失败');
    } finally {
      setSubmittingComment(false);
    }
  }

  function openTaskDrawer(mode: TaskDrawerMode, task?: TaskSummary) {
    setTaskDrawerMode(mode);
    setEditingTaskId(task?.taskId ?? null);
    setTaskDrawerOpen(true);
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
      requirementId: selectedRequirementId,
      title: '',
      description: '',
      taskType: selectedRequirement?.requirementType === 'RESEARCH' ? 'RESEARCH_TASK' : 'DEV_TASK',
      phase: selectedRequirement?.requirementType === 'RESEARCH' ? '实验验证' : '开发执行',
      priority: 2,
      assigneeUserId: actorId,
      reviewerUserId: undefined,
      estimatedHours: 4,
      plannedStartTime: dayjs(),
      plannedEndTime: dayjs().add(1, 'day')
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
    setSavingTask(true);
    try {
      const payload: TaskUpsertPayload = {
        ...values,
        plannedStartTime: values.plannedStartTime.format('YYYY-MM-DD HH:mm:ss'),
        plannedEndTime: values.plannedEndTime.format('YYYY-MM-DD HH:mm:ss')
      };
      if (taskDrawerMode === 'CREATE') {
        await createTask(payload, actorId);
      } else if (editingTaskId) {
        await updateTask(editingTaskId, payload, actorId);
      }
      apiMessage.success(taskDrawerMode === 'CREATE' ? '任务已创建' : '任务已更新');
      setTaskDrawerOpen(false);
      await loadTasks();
      setLifecycleVersion((value) => value + 1);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '任务保存失败');
    } finally {
      setSavingTask(false);
    }
  }

  return (
    <div className="workspace-stack">
      {contextHolder}
      <div className="workspace-head">
        <div>
          <Title level={2} style={{ margin: 0 }}>
            需求协同工作区
          </Title>
          <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
            把需求摘要、生命周期、关联任务和评论输入收敛在一个页面里，便于协同推进。
          </Paragraph>
        </div>
        <Select style={{ minWidth: 280 }} value={actorId} options={actorOptions} onChange={setActorId} />
      </div>

      {sessionUser ? (
        <Alert
          type="info"
          showIcon
          message={`当前操作者：${sessionUser.displayName} / ${sessionUser.roles}`}
          description={`当前权限：${sessionUser.permissions.join('、')}`}
        />
      ) : null}

      <div className="hub-grid">
        <Card className="panel-card" loading={loading} styles={{ body: { padding: 20 } }}>
          <Space direction="vertical" size={16} style={{ width: '100%' }}>
            <Search
              allowClear
              placeholder="搜索需求标题或编号"
              onSearch={setKeyword}
              onChange={(event) => setKeyword(event.target.value)}
            />

            <List
              split={false}
              dataSource={requirements}
              renderItem={(item) => (
                <List.Item
                  className={`config-list-item ${selectedRequirementId === item.requirementId ? 'config-list-item-active' : ''}`}
                  onClick={() => {
                    setSelectedRequirementId(item.requirementId);
                    onRequirementChange?.(item.requirementId);
                    setLifecycleVersion((value) => value + 1);
                  }}
                >
                  <div>
                    <strong>{item.title}</strong>
                    <Paragraph type="secondary" style={{ margin: '4px 0 0' }}>
                      {item.requirementNo} / {item.projectName}
                    </Paragraph>
                  </div>
                  <Tag color={item.delayedTaskCount > 0 ? 'error' : 'blue'}>{item.currentPhase}</Tag>
                </List.Item>
              )}
            />
          </Space>
        </Card>

        <RequirementLifecycleView
          key={`${selectedRequirementId}-${lifecycleVersion}`}
          request={(requirementId) => fetchRequirementLifecycle(requirementId, actorId)}
          requirementId={selectedRequirementId}
        />

        <Space direction="vertical" size={18} style={{ width: '100%' }}>
          <Card className="panel-card" styles={{ body: { padding: 24 } }}>
            <div className="panel-header">
              <div>
                <Title level={4} style={{ margin: 0 }}>
                  需求摘要
                </Title>
                <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                  当前选中需求的关键交付信息。
                </Paragraph>
              </div>
              <Tag color="blue">{selectedRequirement?.requirementType ?? '-'}</Tag>
            </div>

            {selectedRequirement ? (
              <div className="timeline-summary" style={{ marginTop: 20 }}>
                <SummaryTile label="负责人" value={selectedRequirement.owner} />
                <SummaryTile label="当前阶段" value={selectedRequirement.currentPhase} />
                <SummaryTile label="状态" value={selectedRequirement.status} />
                <SummaryTile label="截止时间" value={selectedRequirement.plannedEndTime} />
              </div>
            ) : (
              <Alert type="info" showIcon message="请先选择一个需求。" />
            )}
          </Card>

          <Card className="panel-card" styles={{ body: { padding: 24 } }}>
            <div className="panel-header">
              <div>
                <Title level={4} style={{ margin: 0 }}>
                  关联任务
                </Title>
                <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                  可在此直接开始、完成，或在需求上下文内维护任务。
                </Paragraph>
              </div>
              <Space wrap>
                <Segmented
                  value={taskStatus ?? 'ALL'}
                  options={[
                    { label: '全部', value: 'ALL' },
                    { label: '待开始', value: 'TODO' },
                    { label: '进行中', value: 'IN_PROGRESS' },
                    { label: '已完成', value: 'COMPLETED' }
                  ]}
                  onChange={(value: string) => setTaskStatus(value === 'ALL' ? undefined : value)}
                />
                {canManageTasks ? (
                  <Button type="primary" onClick={() => openTaskDrawer('CREATE')}>
                    新建任务
                  </Button>
                ) : null}
              </Space>
            </div>

            <Table
              rowKey={(row) => row.taskId}
              pagination={{ pageSize: 6 }}
              style={{ marginTop: 18 }}
              columns={[
                { title: '任务', dataIndex: 'title' },
                { title: '负责人', dataIndex: 'assignee', width: 110 },
                { title: '状态', render: (_, row) => <Tag color={row.overdueFlag ? 'error' : row.status === 'COMPLETED' ? 'success' : 'blue'}>{row.status}</Tag>, width: 120 },
                { title: '截止', dataIndex: 'plannedEndTime', width: 170 },
                {
                  title: '操作',
                  width: 240,
                  render: (_, row) => (
                    <Space wrap>
                      {canManageTasks ? (
                        <Button size="small" onClick={() => openTaskDrawer('EDIT', row)}>
                          编辑
                        </Button>
                      ) : null}
                      {row.status !== 'IN_PROGRESS' && row.status !== 'COMPLETED'
                        ? <Button size="small" onClick={() => void handleStart(row.taskId)}>开始</Button>
                        : null}
                      {row.status === 'IN_PROGRESS'
                        ? <Button size="small" type="primary" onClick={() => openComplete(row)}>完成</Button>
                        : null}
                    </Space>
                  )
                }
              ]}
              dataSource={tasks}
            />
          </Card>

          <Card className="panel-card" styles={{ body: { padding: 24 } }}>
            <div className="panel-header">
              <div>
                <Title level={4} style={{ margin: 0 }}>
                  发表评论
                </Title>
                <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                  评论会直接进入需求生命周期时间轴。
                </Paragraph>
              </div>
              <Button type="primary" loading={submittingComment} onClick={() => void handleCommentSubmit()}>
                发送评论
              </Button>
            </div>

            <Space direction="vertical" size={16} style={{ width: '100%', marginTop: 18 }}>
              <Segmented
                value={commentTarget}
                options={[
                  { label: '评论需求', value: 'REQUIREMENT' },
                  { label: '评论任务', value: 'TASK' }
                ]}
                onChange={(value) => setCommentTarget(value as 'REQUIREMENT' | 'TASK')}
              />

              {commentTarget === 'TASK' ? (
                <Select
                  allowClear
                  value={commentTaskId}
                  options={taskOptions}
                  onChange={setCommentTaskId}
                  placeholder="选择一个任务"
                />
              ) : null}

              <TextArea
                rows={5}
                value={commentContent}
                onChange={(event) => setCommentContent(event.target.value)}
                placeholder="输入评论内容，例如风险说明、沟通结论、需要补充的验证点等"
              />
            </Space>
          </Card>
        </Space>
      </div>

      <Modal
        title={completingTask ? `完成任务：${completingTask.title}` : '完成任务'}
        open={Boolean(completingTask)}
        onCancel={() => setCompletingTask(null)}
        onOk={() => void handleComplete()}
        okText="确认完成"
      >
        <Space direction="vertical" size={16} style={{ width: '100%' }}>
          <InputNumber
            min={0.5}
            max={40}
            step={0.5}
            style={{ width: '100%' }}
            value={completeActualHours ?? undefined}
            onChange={(value) => setCompleteActualHours(value ?? null)}
            placeholder="实际工时"
          />
          <TextArea
            rows={4}
            value={completeDelayReason}
            onChange={(event) => setCompleteDelayReason(event.target.value)}
            placeholder="若任务逾期，请填写延期原因"
          />
        </Space>
      </Modal>

      <Drawer
        title={taskDrawerMode === 'CREATE' ? '在需求下新建任务' : '编辑需求任务'}
        width={560}
        open={taskDrawerOpen}
        onClose={() => setTaskDrawerOpen(false)}
        extra={<Button type="primary" loading={savingTask} onClick={() => taskForm.submit()}>保存</Button>}
      >
        <Form form={taskForm} layout="vertical" onFinish={(values) => void submitTask(values)}>
          <Form.Item label="所属需求" name="requirementId" rules={[{ required: true }]}>
            <Select options={requirements.map((requirement) => ({
              label: `${requirement.requirementNo} / ${requirement.title}`,
              value: requirement.requirementId
            }))} />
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
