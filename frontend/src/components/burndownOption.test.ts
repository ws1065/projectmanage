import { describe, expect, it } from 'vitest';
import { buildBurndownOption } from './burndownOption';
import type { BurndownPayload } from '../types/report';

const payload: BurndownPayload = {
  iterationName: 'Phoenix 2.4.0',
  scopeType: 'ITERATION',
  remainingHours: 14,
  totalEstimatedHours: 80,
  consumedHours: 66,
  completionRate: 82,
  delayedTaskCount: 1,
  riskSummary: '风险摘要',
  nextCheckpoint: '04-16 18:00',
  phases: [
    { phase: '开发执行', owner: 'Ming', estimatedHours: 60 }
  ],
  records: [
    { date: '04-14', remainingHours: 80, completedHours: 0, idealRemainingHours: 80 },
    { date: '04-15', remainingHours: 52, completedHours: 28, idealRemainingHours: 40 },
    { date: '04-16', remainingHours: 14, completedHours: 66, idealRemainingHours: 0 }
  ]
};

describe('buildBurndownOption', () => {
  it('should map dates and values into chart series', () => {
    const option = buildBurndownOption(payload);
    const xAxis = option.xAxis as { data: string[] };
    const series = option.series as Array<{ data: number[] }>;

    expect(xAxis.data).toEqual(['04-14', '04-15', '04-16']);
    expect(series[0].data).toEqual([80, 52, 14]);
    expect(series[1].data).toEqual([80, 40, 0]);
    expect(series[2].data).toEqual([0, 28, 66]);
  });
});
