import type { TaskCompletePayload, TaskSummary, TaskUpsertPayload } from '../types/task';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchTasks(filters: {
  requirementId?: number;
  assigneeUserId?: number;
  status?: string;
  keyword?: string;
} = {}): Promise<TaskSummary[]> {
  const params = new URLSearchParams();
  if (filters.requirementId) {
    params.set('requirementId', String(filters.requirementId));
  }
  if (filters.assigneeUserId) {
    params.set('assigneeUserId', String(filters.assigneeUserId));
  }
  if (filters.status) {
    params.set('status', filters.status);
  }
  if (filters.keyword) {
    params.set('keyword', filters.keyword);
  }
  const query = params.toString();
  return fetchJson<TaskSummary[]>(`${API_BASE_URL}/tasks${query ? `?${query}` : ''}`);
}

export async function createTask(payload: TaskUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/tasks`, {
    method: 'POST',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

export async function updateTask(taskId: number, payload: TaskUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/tasks/${taskId}`, {
    method: 'PUT',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

export async function startTask(taskId: number, actorId: number) {
  return fetchJson(`${API_BASE_URL}/tasks/${taskId}/start`, {
    method: 'POST',
    headers: {
      'X-User-Id': String(actorId)
    }
  });
}

export async function completeTask(taskId: number, actorId: number, payload: TaskCompletePayload) {
  return fetchJson(`${API_BASE_URL}/tasks/${taskId}/complete`, {
    method: 'POST',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

async function fetchJson<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    ...init,
    headers: {
      Accept: 'application/json',
      ...(init?.headers ?? {})
    }
  });
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.json() as Promise<T>;
}

function buildJsonHeaders(actorId: number) {
  return {
    'Content-Type': 'application/json',
    'X-User-Id': String(actorId)
  };
}
