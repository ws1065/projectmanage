export interface NotificationConfig {
  id?: number;
  configName: string;
  channel: string;
  reminderLevel: string;
  offsetUnit: string;
  offsetValue: number;
  repeatEnabled: boolean;
  repeatIntervalMinutes?: number | null;
  scopeType: string;
  scopeRefId?: number | null;
  targetType: string;
  enabled: boolean;
}

export interface ReminderCandidate {
  configId: number;
  configName: string;
  channel: string;
  reminderLevel: string;
  targetType: string;
  targetId: number;
  title: string;
  owner: string;
  scopeName: string;
  reminderType: 'UPCOMING' | 'OVERDUE';
  plannedEndTime: string;
  dueInMinutes: number;
  message: string;
}

export interface ReminderDispatchResult {
  totalCandidates: number;
  dispatchedCount: number;
  channels: string[];
  executedAt: string;
  summary: string;
}

export interface NotificationChannelStatus {
  channel: 'EMAIL' | 'DINGTALK';
  configured: boolean;
  dispatchEnabled: boolean;
  message: string;
}

export interface NotificationChannelVerify {
  channel: 'EMAIL' | 'DINGTALK';
  available: boolean;
  message: string;
}

export interface ImportAdapter {
  sourceType: 'EXCEL' | 'GIT' | 'ZENTAO';
  displayName: string;
  executable: boolean;
  acceptedFileTypes: string[];
  description: string;
}

export interface ImportPreviewRow {
  rowNumber: number;
  requirementTitle: string;
  taskTitle: string;
  assignee: string;
  taskType: string;
  valid: boolean;
  errors: string[];
}

export interface ImportPreview {
  sourceType: string;
  totalRows: number;
  validRows: number;
  invalidRows: number;
  message: string;
  rows: ImportPreviewRow[];
}

export interface ImportExecutionResult {
  batchNo: string;
  sourceType: string;
  status: string;
  totalCount: number;
  successCount: number;
  failureCount: number;
  message: string;
}

export interface ImportBatch {
  id: number;
  sourceSystem: string;
  batchNo: string;
  fileName: string;
  status: string;
  totalCount: number;
  successCount: number;
  failureCount: number;
  errorMessage?: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface AuditLogEntry {
  id: number;
  entityType: string;
  entityId: number;
  requirementId?: number | null;
  taskId?: number | null;
  actionType: string;
  commentType: string;
  operator: string;
  relatedTitle: string;
  content: string;
  createdAt: string;
}
