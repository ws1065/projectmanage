import { Alert, Card, Collapse, Input, List, Segmented, Space, Table, Tag, Typography } from 'antd';
import { useEffect, useMemo, useState } from 'react';
import { fetchProjectOverview, fetchRequirementSummaries, fetchTeamOverview } from '../services/managementService';
import type { ProjectOverview, RequirementSummary, TeamOverview } from '../types/management';

const { Paragraph, Text, Title } = Typography;
const { Search } = Input;

export function ManagementWorkspace() {
  const [tab, setTab] = useState<'TEAMS' | 'PROJECTS' | 'REQUIREMENTS'>('TEAMS');
  const [teams, setTeams] = useState<TeamOverview[]>([]);
  const [projects, setProjects] = useState<ProjectOverview[]>([]);
  const [requirements, setRequirements] = useState<RequirementSummary[]>([]);
  const [requirementType, setRequirementType] = useState<'ALL' | 'PRODUCT' | 'RESEARCH'>('ALL');
  const [keyword, setKeyword] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    void reload();
  }, []);

  useEffect(() => {
    void loadRequirements(requirementType === 'ALL' ? undefined : requirementType, keyword || undefined);
  }, [requirementType, keyword]);

  const activeTeamCount = useMemo(() => teams.length, [teams]);
  const activeProjectCount = useMemo(() => projects.length, [projects]);
  const requirementCount = useMemo(() => requirements.length, [requirements]);

  async function reload() {
    setLoading(true);
    setError(null);
    try {
      const [teamResponse, projectResponse, requirementResponse] = await Promise.all([
        fetchTeamOverview(),
        fetchProjectOverview(),
        fetchRequirementSummaries()
      ]);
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
      const requirementResponse = await fetchRequirementSummaries(nextRequirementType, nextKeyword);
      setRequirements(requirementResponse);
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : '需求列表加载失败');
    }
  }

  return (
    <div className="workspace-stack">
      <div className="workspace-head">
        <div>
          <Title level={2} style={{ margin: 0 }}>
            基础管理工作区
          </Title>
          <Paragraph type="secondary" style={{ margin: '8px 0 0' }}>
            在这里查看团队成员、项目与迭代，以及需求摘要列表，为后续权限与编辑能力打底。
          </Paragraph>
        </div>
        <Space wrap>
          <Tag color="blue">团队 {activeTeamCount}</Tag>
          <Tag color="purple">项目 {activeProjectCount}</Tag>
          <Tag color="gold">需求 {requirementCount}</Tag>
        </Space>
      </div>

      <Card className="panel-card" loading={loading} styles={{ body: { padding: 24 } }}>
        <div className="panel-header">
          <div>
            <Title level={4} style={{ margin: 0 }}>
              管理视图切换
            </Title>
            <Paragraph type="secondary" style={{ margin: '6px 0 0' }}>
              首版提供只读摘要视图，下一步可以继续扩展编辑与权限控制。
            </Paragraph>
          </div>
          <Segmented
            value={tab}
            onChange={(value) => setTab(value as 'TEAMS' | 'PROJECTS' | 'REQUIREMENTS')}
            options={[
              { label: '团队', value: 'TEAMS' },
              { label: '项目 / 迭代', value: 'PROJECTS' },
              { label: '需求列表', value: 'REQUIREMENTS' }
            ]}
          />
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
                  <Space wrap>
                    <Tag>{project.projectType}</Tag>
                    <Tag color="blue">需求 {project.requirementCount}</Tag>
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
                    { title: '结束', dataIndex: 'plannedEndDate', width: 140 }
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
                { title: '截止时间', dataIndex: 'plannedEndTime', width: 170 }
              ]}
              dataSource={requirements}
            />
          </Space>
        ) : null}
      </Card>
    </div>
  );
}
