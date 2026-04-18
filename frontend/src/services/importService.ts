import type { ImportAdapter, ImportBatch, ImportExecutionResult, ImportPreview } from '../types/operations';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchImportAdapters(actorId: number): Promise<ImportAdapter[]> {
  return fetchJson<ImportAdapter[]>(`${API_BASE_URL}/imports/adapters`, actorId);
}

export async function fetchImportBatches(actorId: number): Promise<ImportBatch[]> {
  return fetchJson<ImportBatch[]>(`${API_BASE_URL}/imports/batches`, actorId);
}

export async function downloadImportTemplate(actorId: number, sourceType: string): Promise<Blob> {
  const response = await fetch(`${API_BASE_URL}/imports/template?sourceType=${sourceType}`, {
    headers: {
      'X-User-Id': String(actorId)
    }
  });
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.blob();
}

export async function previewImport(actorId: number, sourceType: string, file: File): Promise<ImportPreview> {
  const formData = new FormData();
  formData.append('file', file);
  return fetchJson<ImportPreview>(`${API_BASE_URL}/imports/preview?sourceType=${sourceType}`, actorId, {
    method: 'POST',
    body: formData,
    headers: {
      'X-User-Id': String(actorId)
    }
  });
}

export async function executeImport(actorId: number, sourceType: string, file: File, operatorUserId = 11): Promise<ImportExecutionResult> {
  const formData = new FormData();
  formData.append('file', file);
  return fetchJson<ImportExecutionResult>(
    `${API_BASE_URL}/imports/execute?sourceType=${sourceType}&operatorUserId=${operatorUserId}`,
    actorId,
    {
      method: 'POST',
      body: formData,
      headers: {
        'X-User-Id': String(actorId)
      }
    }
  );
}

async function fetchJson<T>(url: string, actorId?: number, init?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    ...init,
    headers: {
      ...(actorId ? { 'X-User-Id': String(actorId) } : {}),
      ...(init?.headers ?? {})
    }
  });
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.json() as Promise<T>;
}
