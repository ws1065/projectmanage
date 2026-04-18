import path from 'node:path';
import { chromium } from 'playwright';

const baseUrl = process.env.PROJECTMAN_SCREENSHOT_BASE_URL ?? 'http://127.0.0.1:4173';
const outDir = '/home/wsw/workspace/projectman/docs/screenshots';

async function capture(page, workspaceLabel, headingText, fileName) {
  if (workspaceLabel) {
    const workspaceSwitch = page.locator('.ant-segmented-item-label').filter({ hasText: workspaceLabel }).first();
    await workspaceSwitch.waitFor({ timeout: 15000 });
    await workspaceSwitch.click();
  }
  await page.getByText(headingText, { exact: true }).waitFor({ timeout: 15000 });
  await page.waitForTimeout(1500);
  await page.screenshot({ path: path.join(outDir, fileName), fullPage: true });
}

const browser = await chromium.launch({ headless: true });
const page = await browser.newPage({ viewport: { width: 1600, height: 2200 } });
page.setDefaultTimeout(20000);

await page.goto(baseUrl, { waitUntil: 'networkidle' });
await page.getByText('研发工时与交付观测台', { exact: true }).waitFor();
await page.waitForTimeout(2000);

await page.screenshot({ path: path.join(outDir, 'dashboard-overview.png'), fullPage: true });
await capture(page, '基础管理', '基础管理工作区', 'management-workspace.png');
await capture(page, '需求协同', '需求协同工作区', 'requirement-hub.png');
await capture(page, '任务工作区', '任务拆分与维护工作区', 'task-workspace.png');
await capture(page, '提醒配置', '提醒配置中心', 'notification-settings.png');
await capture(page, '导入中心', '导入中心', 'import-center.png');
await capture(page, '审计与导出', '审计与导出工作区', 'audit-export.png');

await browser.close();
