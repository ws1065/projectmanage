const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function createComment(
  actorId: number,
  payload: {
    entityType: 'REQUIREMENT' | 'TASK';
    entityId: number;
    content: string;
  }
) {
  const response = await fetch(`${API_BASE_URL}/comments`, {
    method: 'POST',
    headers: {
      Accept: 'application/json',
      'Content-Type': 'application/json',
      'X-User-Id': String(actorId)
    },
    body: JSON.stringify(payload)
  });
  if (!response.ok) {
    throw new Error((await response.text()) || `请求失败: ${response.status}`);
  }
  return response.json();
}
