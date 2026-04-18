import {
  Alert,
  Button,
  Card,
  List,
  Space,
  Table,
  Tag,
  Typography,
  Upload,
  message
} from 'antd';
import type { UploadFile } from 'antd/es/upload/interface';
import { useEffect, useMemo, useState } from 'react';
import { downloadImportTemplate, executeImport, fetchImportAdapters, fetchImportBatches, previewImport } from '../services/importService';
import type { ImportAdapter, ImportBatch, ImportExecutionResult, ImportPreview } from '../types/operations';
import type { SessionUser } from '../types/session';

const { Paragraph, Text, Title } = Typography;

export function ImportCenterPanel({
  actorId,
  sessionUser
}: {
  actorId: number;
  sessionUser: SessionUser | null;
}) {
  const [adapters, setAdapters] = useState<ImportAdapter[]>([]);
  const [selectedSourceType, setSelectedSourceType] = useState<ImportAdapter['sourceType']>('EXCEL');
  const [fileList, setFileList] = useState<UploadFile[]>([]);
  const [preview, setPreview] = useState<ImportPreview | null>(null);
  const [execution, setExecution] = useState<ImportExecutionResult | null>(null);
  const [batches, setBatches] = useState<ImportBatch[]>([]);
  const [loading, setLoading] = useState(true);
  const [previewing, setPreviewing] = useState(false);
  const [executing, setExecuting] = useState(false);
  const [apiMessage, contextHolder] = message.useMessage();

  const canViewImport = sessionUser?.permissions.includes('VIEW_IMPORTS') ?? false;
  const canViewBatches = sessionUser?.permissions.includes('VIEW_IMPORT_BATCHES') ?? false;
  const canExecuteImport = sessionUser?.permissions.includes('EXECUTE_IMPORTS') ?? false;

  useEffect(() => {
    void loadAdapters();
  }, [actorId]);

  const selectedAdapter = useMemo(
    () => adapters.find((adapter) => adapter.sourceType === selectedSourceType) ?? null,
    [adapters, selectedSourceType]
  );

  async function loadAdapters() {
    setLoading(true);
    try {
      const response = canViewImport ? await fetchImportAdapters(actorId) : [];
      const batchResponse = canViewBatches ? await fetchImportBatches(actorId) : [];
      setAdapters(response);
      setBatches(batchResponse);
      if (response.length > 0) {
        setSelectedSourceType(response[0].sourceType);
      }
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '导入适配器加载失败');
    } finally {
      setLoading(false);
    }
  }

  async function handlePreview() {
    const file = fileList[0]?.originFileObj;
    if (!file) {
      apiMessage.warning('请先选择要导入的文件');
      return;
    }
    setPreviewing(true);
    try {
      const response = await previewImport(actorId, selectedSourceType, file);
      setPreview(response);
      setExecution(null);
      apiMessage.success('导入预览已生成');
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '导入预览失败');
    } finally {
      setPreviewing(false);
    }
  }

  async function handleExecute() {
    const file = fileList[0]?.originFileObj;
    if (!file) {
      apiMessage.warning('请先选择要导入的文件');
      return;
    }
    setExecuting(true);
    try {
      const response = await executeImport(actorId, selectedSourceType, file, actorId);
      setExecution(response);
      apiMessage.success(response.message);
      const previewResponse = await previewImport(actorId, selectedSourceType, file);
      setPreview(previewResponse);
      const batchResponse = canViewBatches ? await fetchImportBatches(actorId) : [];
      setBatches(batchResponse);
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '导入执行失败');
    } finally {
      setExecuting(false);
    }
  }

  async function handleDownloadTemplate() {
    try {
      const blob = await downloadImportTemplate(actorId, selectedSourceType);
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `${selectedSourceType.toLowerCase()}-import-template${selectedSourceType === 'EXCEL' ? '.xlsx' : '.json'}`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
      apiMessage.success('模板已开始下载');
    } catch (error) {
      apiMessage.error(error instanceof Error ? error.message : '模板下载失败');
    }
  }

  return (
    <div className="workspace-stack">
      {contextHolder}
      {!canViewImport ? (
        <Alert type="warning" showIcon message="当前角色没有导入中心访问权限。" />
      ) : (
        <>
          <div className="workspace-head">
            <div>
              <Title level={2} style={{ margin: 0 }}>
                导入中心
              </Title>
              <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
                支持 Excel 模板导入、Git 结构化 JSON 导入，并保留禅道版本适配接口。
              </Paragraph>
            </div>
          </div>

          <div className="workspace-grid">
            <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
              <Space direction="vertical" size={18} style={{ width: '100%' }}>
                <div className="panel-header">
                  <div>
                    <Title level={4} style={{ margin: 0 }}>
                      适配器列表
                    </Title>
                    <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                      先选择导入源，再上传对应格式文件。
                    </Paragraph>
                  </div>
                </div>

                <List
                  split={false}
                  dataSource={adapters}
                  renderItem={(adapter) => (
                    <List.Item
                      className={`config-list-item ${selectedSourceType === adapter.sourceType ? 'config-list-item-active' : ''}`}
                      onClick={() => {
                        setSelectedSourceType(adapter.sourceType);
                        setPreview(null);
                        setExecution(null);
                      }}
                    >
                      <div>
                        <strong>{adapter.displayName}</strong>
                        <Paragraph type="secondary" style={{ margin: '4px 0 0' }}>
                          {adapter.description}
                        </Paragraph>
                        <Space wrap>
                          {adapter.acceptedFileTypes.map((type) => (
                            <Tag key={type}>{type}</Tag>
                          ))}
                        </Space>
                      </div>
                      <Tag color={adapter.executable ? 'success' : 'default'}>
                        {adapter.executable ? '可执行' : '接口预留'}
                      </Tag>
                    </List.Item>
                  )}
                />
              </Space>
            </Card>

            <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
              <Space direction="vertical" size={18} style={{ width: '100%' }}>
                <div className="panel-header">
                  <div>
                    <Title level={4} style={{ margin: 0 }}>
                      文件上传与执行
                    </Title>
                    <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                      当前导入源：{selectedAdapter?.displayName ?? selectedSourceType}
                    </Paragraph>
                  </div>
                  <Space>
                    <Button onClick={() => void handleDownloadTemplate()}>
                      下载模板
                    </Button>
                    {canExecuteImport ? (
                      <>
                        <Button onClick={() => void handlePreview()} loading={previewing}>
                          预览
                        </Button>
                        <Button
                          type="primary"
                          onClick={() => void handleExecute()}
                          loading={executing}
                          disabled={!selectedAdapter?.executable}
                        >
                          执行导入
                        </Button>
                      </>
                    ) : null}
                  </Space>
                </div>

                <Upload
                  beforeUpload={() => false}
                  maxCount={1}
                  fileList={fileList}
                  onChange={({ fileList: nextFileList }) => setFileList(nextFileList)}
                >
                  <Button>选择文件</Button>
                </Upload>

                {execution ? (
                  <Alert
                    type={execution.status === 'SUCCESS' ? 'success' : 'error'}
                    showIcon
                    message={`${execution.message} 批次号：${execution.batchNo}`}
                  />
                ) : (
                  <Alert
                    type="info"
                    showIcon
                    message={canExecuteImport
                      ? '建议先下载模板，再做预览和执行。对于禅道适配器，当前仅保留扩展接口。'
                      : '当前角色不可执行导入，但可以查看可用适配器和下载模板。'}
                  />
                )}
              </Space>
            </Card>
          </div>

          <Card className="panel-card" styles={{ body: { padding: 24 } }}>
            <div className="panel-header">
              <div>
                <Title level={4} style={{ margin: 0 }}>
                  导入预览
                </Title>
                <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                  预览会校验项目、迭代、责任人和时间字段是否可落库。
                </Paragraph>
              </div>
              {preview ? (
                <Space wrap>
                  <Tag color="blue">总行数 {preview.totalRows}</Tag>
                  <Tag color="success">有效 {preview.validRows}</Tag>
                  <Tag color={preview.invalidRows > 0 ? 'error' : 'default'}>无效 {preview.invalidRows}</Tag>
                </Space>
              ) : null}
            </div>

            {!preview ? (
              <Alert type="info" showIcon message="选择文件后点击“预览”查看导入结果。" />
            ) : (
              <>
                <Paragraph>{preview.message}</Paragraph>
                <Table
                  rowKey={(row) => `${row.rowNumber}-${row.taskTitle}`}
                  pagination={{ pageSize: 6 }}
                  columns={[
                    { title: '行号', dataIndex: 'rowNumber', width: 90 },
                    { title: 'Requirement', dataIndex: 'requirementTitle' },
                    { title: 'Task', dataIndex: 'taskTitle' },
                    { title: '责任人', dataIndex: 'assignee', width: 120 },
                    { title: '类型', dataIndex: 'taskType', width: 130 },
                    {
                      title: '校验',
                      dataIndex: 'valid',
                      width: 120,
                      render: (valid: boolean) => <Tag color={valid ? 'success' : 'error'}>{valid ? '通过' : '失败'}</Tag>
                    },
                    {
                      title: '错误信息',
                      dataIndex: 'errors',
                      render: (errors: string[]) => errors.length === 0 ? <Text type="secondary">-</Text> : errors.join('；')
                    }
                  ]}
                  dataSource={preview.rows}
                />
              </>
            )}
          </Card>

          {canViewBatches ? (
            <Card className="panel-card" styles={{ body: { padding: 24 } }}>
              <div className="panel-header">
                <div>
                  <Title level={4} style={{ margin: 0 }}>
                    最近批次
                  </Title>
                  <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
                    展示最近导入执行的批次状态和结果摘要。
                  </Paragraph>
                </div>
              </div>

              <List
                split={false}
                dataSource={batches}
                renderItem={(batch) => (
                  <List.Item className="config-list-item">
                    <div>
                      <strong>{batch.batchNo}</strong>
                      <Paragraph type="secondary" style={{ margin: '4px 0 0' }}>
                        {batch.sourceSystem} / {batch.fileName ?? '无文件名'} / {batch.createdAt}
                      </Paragraph>
                      {batch.errorMessage ? <Text type="danger">{batch.errorMessage}</Text> : null}
                    </div>
                    <Space wrap>
                      <Tag color={batch.status === 'SUCCESS' ? 'success' : batch.status === 'FAILED' ? 'error' : 'default'}>
                        {batch.status}
                      </Tag>
                      <Tag>成功 {batch.successCount}</Tag>
                      <Tag>失败 {batch.failureCount}</Tag>
                    </Space>
                  </List.Item>
                )}
              />
            </Card>
          ) : null}
        </>
      )}
    </div>
  );
}
