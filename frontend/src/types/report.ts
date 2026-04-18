export interface BurndownPoint {
  date: string;
  remainingHours: number;
  completedHours: number;
  idealRemainingHours: number;
}

export interface BurndownPayload {
  iterationName: string;
  scopeType: 'ITERATION' | 'RESEARCH';
  remainingHours: number;
  totalEstimatedHours: number;
  delayedTaskCount: number;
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
  items: RequirementLifecycleItem[];
}
