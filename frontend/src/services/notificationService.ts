import type {
  NotificationChannelStatus,
  NotificationChannelVerify,
  NotificationConfig,
  ReminderCandidate,
  ReminderDispatchResult
} from '../types/operations';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchNotificationConfigs(actorId: number): Promise<NotificationConfig[]> {
  return fetchJson<NotificationConfig[]>(`${API_BASE_URL}/notifications/configs`, undefined, actorId);
}

export async function saveNotificationConfig(actorId: number, payload: NotificationConfig): Promise<NotificationConfig> {
  return fetchJson<NotificationConfig>(`${API_BASE_URL}/notifications/configs`, {
    method: 'POST',
    headers: {
      'X-User-Id': String(actorId),
      'Content-Type': 'application/json',
      Accept: 'application/json'
    },
    body: JSON.stringify(payload)
  }, actorId);
}

export async function fetchReminderPreview(actorId: number, at?: string): Promise<ReminderCandidate[]> {
  const params = new URLSearchParams();
  if (at) {
    params.set('at', at);
  }
  const queryString = params.toString();
  return fetchJson<ReminderCandidate[]>(
    `${API_BASE_URL}/notifications/reminders/preview${queryString ? `?${queryString}` : ''}`,
    undefined,
    actorId
  );
}

export async function dispatchReminders(actorId: number, at?: string): Promise<ReminderDispatchResult> {
  const params = new URLSearchParams();
  if (at) {
    params.set('at', at);
  }
  const queryString = params.toString();
  return fetchJson<ReminderDispatchResult>(
    `${API_BASE_URL}/notifications/reminders/dispatch${queryString ? `?${queryString}` : ''}`,
    {
      method: 'POST',
      headers: {
        'X-User-Id': String(actorId)
      }
    },
    actorId
  );
}

export async function fetchNotificationChannelStatus(actorId: number): Promise<NotificationChannelStatus[]> {
  return fetchJson<NotificationChannelStatus[]>(`${API_BASE_URL}/notifications/channels/status`, undefined, actorId);
}

export async function verifyNotificationChannel(actorId: number, channel: 'EMAIL' | 'DINGTALK'): Promise<NotificationChannelVerify> {
  return fetchJson<NotificationChannelVerify>(
    `${API_BASE_URL}/notifications/channels/verify?channel=${channel}`,
    undefined,
    actorId
  );
}

async function fetchJson<T>(url: string, init?: RequestInit, actorId?: number): Promise<T> {
  const response = await fetch(url, {
    ...init,
    headers: {
      Accept: 'application/json',
      ...(actorId ? { 'X-User-Id': String(actorId) } : {}),
      ...(init?.headers ?? {})
    }
  });
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.json() as Promise<T>;
}
