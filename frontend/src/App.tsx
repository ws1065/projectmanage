import { Col, Layout, Row, Space, Typography } from 'antd';
import { BurndownChartCard } from './components/BurndownChartCard';
import { RequirementLifecycleView } from './components/RequirementLifecycleView';
import { mockBurndownRequest, mockLifecycleRequest } from './services/mockReportService';

const { Content } = Layout;
const { Paragraph, Title } = Typography;

export default function App() {
  return (
    <Layout className="app-shell">
      <Content className="app-content">
        <Space direction="vertical" size={28} className="hero-copy">
          <span className="eyebrow">Projectman / 研发效能视图</span>
          <Title level={1}>团队工时与交付观测台</Title>
          <Paragraph>
            这是一版用于演示的前端核心组件骨架：左侧是迭代燃尽图的数据装载逻辑，右侧是一页式需求全生命周期视图。
          </Paragraph>
        </Space>

        <Row gutter={[24, 24]}>
          <Col xs={24} xl={14}>
            <BurndownChartCard
              title="Phoenix 2.4.0 迭代燃尽"
              subtitle="工作日口径，含缺陷修复工时"
              request={mockBurndownRequest}
            />
          </Col>
          <Col xs={24} xl={10}>
            <RequirementLifecycleView request={mockLifecycleRequest} requirementId={10101} />
          </Col>
        </Row>
      </Content>
    </Layout>
  );
}
