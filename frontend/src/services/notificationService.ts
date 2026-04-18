import type { NotificationConfig, ReminderCandidate, ReminderDispatchResult } from '../types/operations';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchNotificationConfigs(): Promise<NotificationConfig[]> {
  return fetchJson<NotificationConfig[]>(`${API_BASE_URL}/notifications/configs`);
}

export async function saveNotificationConfig(payload: NotificationConfig): Promise<NotificationConfig> {
  return fetchJson<NotificationConfig>(`${API_BASE_URL}/notifications/configs`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Accept: 'application/json'
    },
    body: JSON.stringify(payload)
  });
}

export async function fetchReminderPreview(at?: string): Promise<ReminderCandidate[]> {
  const params = new URLSearchParams();
  if (at) {
    params.set('at', at);
  }
  const queryString = params.toString();
  return fetchJson<ReminderCandidate[]>(
    `${API_BASE_URL}/notifications/reminders/preview${queryString ? `?${queryString}` : ''}`
  );
}

export async function dispatchReminders(at?: string): Promise<ReminderDispatchResult> {
  const params = new URLSearchParams();
  if (at) {
    params.set('at', at);
  }
  const queryString = params.toString();
  return fetchJson<ReminderDispatchResult>(
    `${API_BASE_URL}/notifications/reminders/dispatch${queryString ? `?${queryString}` : ''}`,
    {
      method: 'POST'
    }
  );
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
