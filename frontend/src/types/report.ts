export type ScopeType = 'ITERATION' | 'RESEARCH';

export interface BurndownPoint {
  date: string;
  remainingHours: number;
  completedHours: number;
  idealRemainingHours: number;
}

export interface BurndownPayload {
  iterationName: string;
  scopeType: ScopeType;
  remainingHours: number;
  totalEstimatedHours: number;
  consumedHours: number;
  completionRate: number;
  delayedTaskCount: number;
  riskSummary: string;
  nextCheckpoint: string;
  records: BurndownPoint[];
  phases: Array<{
    phase: string;
    owner: string;
    estimatedHours: number;
  }>;
}

export interface RequirementLifecycleItem {
  id: string;
  occurredAt: string;
  title: string;
  phase: string;
  type: 'SYSTEM' | 'COMMENT' | 'REVIEW';
  operator: string;
  status: string;
  description?: string;
}

export interface RequirementLifecyclePayload {
  requirementId: number;
  title: string;
  type: 'PRODUCT' | 'RESEARCH';
  projectName: string;
  iterationName: string;
  owner: string;
  currentPhase: string;
  status: string;
  estimatedHours: number;
  actualHours: number;
  delayedTaskCount: number;
  bugFixHours: number;
  acceptanceTarget: string;
  focusTasks: Array<{
    id: string;
    title: string;
    owner: string;
    status: string;
    eta: string;
    riskLevel: 'LOW' | 'MEDIUM' | 'HIGH';
  }>;
  items: RequirementLifecycleItem[];
}

export interface TeamLoadMember {
  id: number;
  name: string;
  role: string;
  projects: string[];
  averageLoad: number;
  peakLoad: number;
  dailyLoads: number[];
}

export interface TeamLoadSnapshot {
  teamCode: string;
  teamName: string;
  monthLabel: string;
  averageLoad: number;
  peakLoad: number;
  freeThreshold: number;
  calendar: string[];
  members: TeamLoadMember[];
  insights: string[];
  freeMembers: Array<{
    name: string;
    role: string;
    availability: string;
  }>;
  overloadedMembers: Array<{
    name: string;
    role: string;
    peakLoad: number;
    reason: string;
  }>;
}
