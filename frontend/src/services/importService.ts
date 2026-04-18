import type { ImportAdapter, ImportBatch, ImportExecutionResult, ImportPreview } from '../types/operations';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchImportAdapters(): Promise<ImportAdapter[]> {
  return fetchJson<ImportAdapter[]>(`${API_BASE_URL}/imports/adapters`);
}

export async function fetchImportBatches(): Promise<ImportBatch[]> {
  return fetchJson<ImportBatch[]>(`${API_BASE_URL}/imports/batches`);
}

export async function downloadImportTemplate(sourceType: string): Promise<Blob> {
  const response = await fetch(`${API_BASE_URL}/imports/template?sourceType=${sourceType}`);
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.blob();
}

export async function previewImport(sourceType: string, file: File): Promise<ImportPreview> {
  const formData = new FormData();
  formData.append('file', file);
  return fetchJson<ImportPreview>(`${API_BASE_URL}/imports/preview?sourceType=${sourceType}`, {
    method: 'POST',
    body: formData
  });
}

export async function executeImport(sourceType: string, file: File, operatorUserId = 11): Promise<ImportExecutionResult> {
  const formData = new FormData();
  formData.append('file', file);
  return fetchJson<ImportExecutionResult>(
    `${API_BASE_URL}/imports/execute?sourceType=${sourceType}&operatorUserId=${operatorUserId}`,
    {
      method: 'POST',
      body: formData
    }
  );
}

async function fetchJson<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, init);
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.json() as Promise<T>;
}
