import type { AuditLogEntry } from '../types/operations';
import type { ScopeType } from '../types/report';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchAuditLogs(filters: {
  entityType?: string;
  operatorUserId?: number;
  keyword?: string;
  limit?: number;
} = {}): Promise<AuditLogEntry[]> {
  const params = new URLSearchParams();
  if (filters.entityType) {
    params.set('entityType', filters.entityType);
  }
  if (filters.operatorUserId) {
    params.set('operatorUserId', String(filters.operatorUserId));
  }
  if (filters.keyword) {
    params.set('keyword', filters.keyword);
  }
  if (filters.limit) {
    params.set('limit', String(filters.limit));
  }
  const query = params.toString();
  return fetchJson<AuditLogEntry[]>(`${API_BASE_URL}/audit/logs${query ? `?${query}` : ''}`);
}

export async function downloadAuditCsv(filters: {
  entityType?: string;
  operatorUserId?: number;
  keyword?: string;
}) {
  const params = new URLSearchParams();
  if (filters.entityType) {
    params.set('entityType', filters.entityType);
  }
  if (filters.operatorUserId) {
    params.set('operatorUserId', String(filters.operatorUserId));
  }
  if (filters.keyword) {
    params.set('keyword', filters.keyword);
  }
  return downloadBlob(`${API_BASE_URL}/audit/export?${params.toString()}`);
}

export async function downloadReportCsv(type: 'requirements' | 'tasks' | 'burndown' | 'team-load', params: Record<string, string>) {
  const query = new URLSearchParams(params).toString();
  return downloadBlob(`${API_BASE_URL}/reports/export/${type}?${query}`);
}

async function fetchJson<T>(url: string): Promise<T> {
  const response = await fetch(url, {
    headers: {
      Accept: 'application/json'
    }
  });
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.json() as Promise<T>;
}

async function downloadBlob(url: string): Promise<Blob> {
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.blob();
}
