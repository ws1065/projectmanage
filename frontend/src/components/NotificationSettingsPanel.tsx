import {
  Alert,
  Button,
  Card,
  Form,
  Input,
  InputNumber,
  List,
  Select,
  Space,
  Switch,
  Tag,
  Typography,
  message
} from 'antd';
import dayjs from 'dayjs';
import { useEffect, useMemo, useState } from 'react';
import { dispatchReminders, fetchNotificationConfigs, fetchReminderPreview, saveNotificationConfig } from '../services/notificationService';
import type { NotificationConfig, ReminderCandidate, ReminderDispatchResult } from '../types/operations';

const { Paragraph, Text, Title } = Typography;

const defaultConfig: NotificationConfig = {
  configName: '',
  channel: 'EMAIL',
  reminderLevel: 'OWNER',
  offsetUnit: 'HOUR',
  offsetValue: 6,
  repeatEnabled: true,
  repeatIntervalMinutes: 120,
  scopeType: 'ALL',
  scopeRefId: null,
  targetType: 'TASK',
  enabled: true
};

export function NotificationSettingsPanel() {
  const [form] = Form.useForm<NotificationConfig>();
  const [configs, setConfigs] = useState<NotificationConfig[]>([]);
  const [reminders, setReminders] = useState<ReminderCandidate[]>([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const [selectedConfigId, setSelectedConfigId] = useState<number | null>(null);
  const [dispatching, setDispatching] = useState(false);
  const [dispatchResult, setDispatchResult] = useState<ReminderDispatchResult | null>(null);
  const [apiMessage, contextHolder] = message.useMessage();

  const selectedConfig = useMemo(
    () => configs.find((config) => config.id === selectedConfigId) ?? null,
    [configs, selectedConfigId]
  );

  useEffect(() => {
    void reload();
  }, []);

  useEffect(() => {
    form.setFieldsValue(selectedConfig ?? defaultConfig);
  }, [form, selectedConfig]);

  async function reload() {
    setLoading(true);
    try {
      const [configResponse, reminderResponse] = await Promise.all([
        fetchNotificationConfigs(),
        fetchReminderPreview(dayjs().format('YYYY-MM-DD HH:mm:ss'))
      ]);
      setConfigs(configResponse);
      setReminders(reminderResponse);
      if (!selectedConfigId && configResponse.length > 0) {
        setSelectedConfigId(configResponse[0].id ?? null);
      }
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '提醒配置加载失败');
    } finally {
      setLoading(false);
    }
  }

  async function handleSubmit(values: NotificationConfig) {
    setSaving(true);
    try {
      const saved = await saveNotificationConfig({
        ...values,
        id: selectedConfig?.id
      });
      apiMessage.success('提醒配置已保存');
      await reload();
      setSelectedConfigId(saved.id ?? null);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '提醒配置保存失败');
    } finally {
      setSaving(false);
    }
  }

  async function handleRefreshPreview() {
    setRefreshing(true);
    try {
      const response = await fetchReminderPreview(dayjs().format('YYYY-MM-DD HH:mm:ss'));
      setReminders(response);
      apiMessage.success('提醒预览已刷新');
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '提醒预览刷新失败');
    } finally {
      setRefreshing(false);
    }
  }

  async function handleDispatch() {
    setDispatching(true);
    try {
      const result = await dispatchReminders(dayjs().format('YYYY-MM-DD HH:mm:ss'));
      setDispatchResult(result);
      apiMessage.success(result.summary);
      await handleRefreshPreview();
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '提醒分发失败');
    } finally {
      setDispatching(false);
    }
  }

  return (
    <div className="workspace-stack">
      {contextHolder}
      <div className="workspace-head">
        <div>
          <Title level={2} style={{ margin: 0 }}>
            提醒配置中心
          </Title>
          <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
            管理邮件 / 钉钉提醒规则，并预览当前时间点会触发的到期与逾期通知。
          </Paragraph>
        </div>
        <Button type="default" onClick={() => {
          setSelectedConfigId(null);
          form.setFieldsValue(defaultConfig);
        }}>
          新建规则
        </Button>
      </div>

      <div className="workspace-grid">
        <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
          <Space direction="vertical" size={18} style={{ width: '100%' }}>
            <div className="panel-header">
              <div>
                <Title level={4} style={{ margin: 0 }}>
                  配置列表
                </Title>
                <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                  当前已启用的提醒规则会参与到期预览。
                </Paragraph>
              </div>
            </div>

            <List
              split={false}
              dataSource={configs}
              renderItem={(config) => (
                <List.Item
                  className={`config-list-item ${selectedConfigId === config.id ? 'config-list-item-active' : ''}`}
                  onClick={() => setSelectedConfigId(config.id ?? null)}
                >
                  <div>
                    <strong>{config.configName}</strong>
                    <Paragraph type="secondary" style={{ margin: '4px 0 0' }}>
                      {config.channel} / 提前 {config.offsetValue} {config.offsetUnit.toLowerCase()}
                    </Paragraph>
                  </div>
                  <Space wrap>
                    <Tag color={config.enabled ? 'success' : 'default'}>{config.enabled ? '启用' : '关闭'}</Tag>
                    <Tag>{config.scopeType}</Tag>
                  </Space>
                </List.Item>
              )}
            />
          </Space>
        </Card>

        <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
          <Form<NotificationConfig>
            form={form}
            layout="vertical"
            initialValues={defaultConfig}
            onFinish={(values) => void handleSubmit(values)}
          >
            <div className="panel-header">
              <div>
                <Title level={4} style={{ margin: 0 }}>
                  {selectedConfig ? '编辑提醒规则' : '新建提醒规则'}
                </Title>
                <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                  首版支持 Task 级提醒，Requirement 级可继续扩展。
                </Paragraph>
              </div>
              <Button type="primary" htmlType="submit" loading={saving}>
                保存配置
              </Button>
            </div>

            <div className="config-form-grid">
              <Form.Item label="配置名称" name="configName" rules={[{ required: true, message: '请输入配置名称' }]}>
                <Input placeholder="如：Phoenix 迭代到期预警" />
              </Form.Item>

              <Form.Item label="提醒渠道" name="channel" rules={[{ required: true }]}>
                <Select
                  options={[
                    { label: '邮件', value: 'EMAIL' },
                    { label: '钉钉', value: 'DINGTALK' }
                  ]}
                />
              </Form.Item>

              <Form.Item label="提醒级别" name="reminderLevel" rules={[{ required: true }]}>
                <Select
                  options={[
                    { label: '责任人', value: 'OWNER' },
                    { label: '责任人 + 负责人', value: 'OWNER_AND_LEAD' },
                    { label: '抄送指定人', value: 'CUSTOM_CC' }
                  ]}
                />
              </Form.Item>

              <Form.Item label="提前量单位" name="offsetUnit" rules={[{ required: true }]}>
                <Select
                  options={[
                    { label: '分钟', value: 'MINUTE' },
                    { label: '小时', value: 'HOUR' },
                    { label: '天', value: 'DAY' }
                  ]}
                />
              </Form.Item>

              <Form.Item label="提前量值" name="offsetValue" rules={[{ required: true }]}>
                <InputNumber min={1} style={{ width: '100%' }} />
              </Form.Item>

              <Form.Item label="重复提醒间隔(分钟)" name="repeatIntervalMinutes">
                <InputNumber min={30} step={30} style={{ width: '100%' }} />
              </Form.Item>

              <Form.Item label="作用范围" name="scopeType" rules={[{ required: true }]}>
                <Select
                  options={[
                    { label: '全部', value: 'ALL' },
                    { label: '项目', value: 'PROJECT' },
                    { label: '迭代', value: 'ITERATION' },
                    { label: '需求', value: 'REQUIREMENT' }
                  ]}
                />
              </Form.Item>

              <Form.Item label="范围 ID" name="scopeRefId">
                <InputNumber min={1} style={{ width: '100%' }} placeholder="如按项目时填 projectId" />
              </Form.Item>

              <Form.Item label="目标对象" name="targetType" rules={[{ required: true }]}>
                <Select options={[{ label: 'Task', value: 'TASK' }, { label: 'Requirement', value: 'REQUIREMENT' }]} />
              </Form.Item>

              <Form.Item label="重复提醒" name="repeatEnabled" valuePropName="checked">
                <Switch />
              </Form.Item>

              <Form.Item label="启用状态" name="enabled" valuePropName="checked">
                <Switch />
              </Form.Item>
            </div>
          </Form>
        </Card>
      </div>

      <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
        <div className="panel-header">
          <div>
            <Title level={4} style={{ margin: 0 }}>
              当前提醒预览
            </Title>
            <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
              以当前时间点为基准，展示会被提醒规则命中的任务。
            </Paragraph>
          </div>
          <Space>
            <Button onClick={() => void handleRefreshPreview()} loading={refreshing}>
              刷新预览
            </Button>
            <Button type="primary" onClick={() => void handleDispatch()} loading={dispatching}>
              执行分发
            </Button>
          </Space>
        </div>

        {dispatchResult ? (
          <Alert
            type="success"
            showIcon
            style={{ marginBottom: 16 }}
            message={`${dispatchResult.summary} 候选 ${dispatchResult.totalCandidates} 条，实际处理 ${dispatchResult.dispatchedCount} 条。`}
          />
        ) : null}

        {reminders.length === 0 ? (
          <Alert type="info" showIcon message="当前没有命中的提醒候选。" />
        ) : (
          <List
            split={false}
            dataSource={reminders}
            renderItem={(reminder) => (
              <List.Item className="reminder-item">
                <div>
                  <div className="timeline-event-meta">
                    <Tag color={reminder.reminderType === 'OVERDUE' ? 'error' : 'gold'}>{reminder.reminderType}</Tag>
                    <Text strong>{reminder.title}</Text>
                    <Text type="secondary">{reminder.owner}</Text>
                  </div>
                  <Paragraph style={{ margin: '8px 0 0' }}>{reminder.message}</Paragraph>
                  <Text type="secondary">
                    {reminder.scopeName} / 截止 {reminder.plannedEndTime}
                  </Text>
                </div>
                <Space wrap>
                  <Tag>{reminder.channel}</Tag>
                  <Tag>{reminder.reminderLevel}</Tag>
                </Space>
              </List.Item>
            )}
          />
        )}
      </Card>
    </div>
  );
}
