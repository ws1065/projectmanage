export interface TaskSummary {
  taskId: number;
  requirementId: number;
  requirementTitle: string;
  projectName: string;
  iterationName: string;
  title: string;
  taskType: string;
  phase: string;
  status: string;
  priority: number;
  assignee: string;
  estimatedHours: number;
  actualHours?: number | null;
  plannedStartTime: string;
  plannedEndTime: string;
  actualStartTime?: string | null;
  actualEndTime?: string | null;
  overdueFlag: boolean;
  delayReason?: string | null;
}

export interface TaskUpsertPayload {
  id?: number;
  requirementId: number;
  title: string;
  description?: string;
  taskType: string;
  phase: string;
  priority: number;
  assigneeUserId: number;
  reviewerUserId?: number | null;
  estimatedHours: number;
  plannedStartTime: string;
  plannedEndTime: string;
}

export interface TaskCompletePayload {
  actualHours?: number;
  delayReason?: string;
}
