import type { EChartsOption } from 'echarts';
import type { BurndownPayload } from '../types/report';

export function buildBurndownOption(payload: BurndownPayload): EChartsOption {
  return {
    backgroundColor: 'transparent',
    color: ['#ba4e34', '#244b56', '#c69b46'],
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      top: 0,
      textStyle: {
        color: '#5d544c'
      }
    },
    grid: {
      left: 20,
      right: 12,
      top: 44,
      bottom: 24,
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: payload.records.map((item) => item.date),
      axisLine: {
        lineStyle: {
          color: '#d7c9b8'
        }
      }
    },
    yAxis: {
      type: 'value',
      name: '剩余工时',
      nameTextStyle: {
        color: '#5d544c'
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(72, 53, 37, 0.08)'
        }
      }
    },
    series: [
      {
        name: '实际剩余',
        type: 'line',
        smooth: true,
        symbolSize: 8,
        areaStyle: {
          color: 'rgba(186, 78, 52, 0.15)'
        },
        data: payload.records.map((item) => item.remainingHours)
      },
      {
        name: '理想剩余',
        type: 'line',
        smooth: true,
        lineStyle: {
          type: 'dashed'
        },
        symbolSize: 6,
        data: payload.records.map((item) => item.idealRemainingHours)
      },
      {
        name: '累计完成',
        type: 'bar',
        barMaxWidth: 18,
        data: payload.records.map((item) => item.completedHours)
      }
    ]
  };
}
