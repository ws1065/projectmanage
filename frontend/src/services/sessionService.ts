import type { SessionActor, SessionUser } from '../types/session';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchSessionMe(actorId?: number): Promise<SessionUser> {
  return fetchJson<SessionUser>(`${API_BASE_URL}/session/me`, actorId);
}

export async function fetchSessionActors(): Promise<SessionActor[]> {
  return fetchJson<SessionActor[]>(`${API_BASE_URL}/session/actors`);
}

async function fetchJson<T>(url: string, actorId?: number): Promise<T> {
  const response = await fetch(url, {
    headers: {
      Accept: 'application/json',
      ...(actorId ? { 'X-User-Id': String(actorId) } : {})
    }
  });
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.json() as Promise<T>;
}
