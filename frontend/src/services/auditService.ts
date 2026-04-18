import type { AuditLogEntry } from '../types/operations';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchAuditLogs(filters: {
  actorId: number;
  entityType?: string;
  operatorUserId?: number;
  actionType?: string;
  dateFrom?: string;
  dateTo?: string;
  keyword?: string;
  limit?: number;
}): Promise<AuditLogEntry[]> {
  const params = new URLSearchParams();
  if (filters.entityType) {
    params.set('entityType', filters.entityType);
  }
  if (filters.operatorUserId) {
    params.set('operatorUserId', String(filters.operatorUserId));
  }
  if (filters.actionType) {
    params.set('actionType', filters.actionType);
  }
  if (filters.dateFrom) {
    params.set('dateFrom', filters.dateFrom);
  }
  if (filters.dateTo) {
    params.set('dateTo', filters.dateTo);
  }
  if (filters.keyword) {
    params.set('keyword', filters.keyword);
  }
  if (filters.limit) {
    params.set('limit', String(filters.limit));
  }
  const query = params.toString();
  return fetchJson<AuditLogEntry[]>(`${API_BASE_URL}/audit/logs${query ? `?${query}` : ''}`, filters.actorId);
}

export async function downloadAuditCsv(filters: {
  actorId: number;
  entityType?: string;
  operatorUserId?: number;
  actionType?: string;
  dateFrom?: string;
  dateTo?: string;
  keyword?: string;
  format?: 'csv' | 'xlsx';
}) {
  const params = new URLSearchParams();
  if (filters.entityType) {
    params.set('entityType', filters.entityType);
  }
  if (filters.operatorUserId) {
    params.set('operatorUserId', String(filters.operatorUserId));
  }
  if (filters.actionType) {
    params.set('actionType', filters.actionType);
  }
  if (filters.dateFrom) {
    params.set('dateFrom', filters.dateFrom);
  }
  if (filters.dateTo) {
    params.set('dateTo', filters.dateTo);
  }
  if (filters.keyword) {
    params.set('keyword', filters.keyword);
  }
  if (filters.format) {
    params.set('format', filters.format);
  }
  return downloadBlob(`${API_BASE_URL}/audit/export?${params.toString()}`, filters.actorId);
}

export async function downloadReport(
  type: 'requirements' | 'tasks' | 'burndown' | 'team-load',
  actorId: number,
  params: Record<string, string>
) {
  const query = new URLSearchParams(params).toString();
  return downloadBlob(`${API_BASE_URL}/reports/export/${type}?${query}`, actorId);
}

async function fetchJson<T>(url: string, actorId: number): Promise<T> {
  const response = await fetch(url, {
    headers: {
      Accept: 'application/json',
      'X-User-Id': String(actorId)
    }
  });
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.json() as Promise<T>;
}

async function downloadBlob(url: string, actorId: number): Promise<Blob> {
  const response = await fetch(url, {
    headers: {
      'X-User-Id': String(actorId)
    }
  });
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.blob();
}
