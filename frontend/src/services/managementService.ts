import type {
  IterationUpsertPayload,
  ProjectOverview,
  ProjectUpsertPayload,
  RequirementSummary,
  RequirementUpsertPayload,
  TeamOverview,
  TeamUpsertPayload
} from '../types/management';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchTeamOverview(actorId?: number): Promise<TeamOverview[]> {
  return fetchJson<TeamOverview[]>(`${API_BASE_URL}/teams/overview`, undefined, actorId);
}

export async function fetchProjectOverview(actorId?: number): Promise<ProjectOverview[]> {
  return fetchJson<ProjectOverview[]>(`${API_BASE_URL}/projects/overview`, undefined, actorId);
}

export async function fetchRequirementSummaries(requirementType?: string, keyword?: string, actorId?: number): Promise<RequirementSummary[]> {
  const params = new URLSearchParams();
  if (requirementType) {
    params.set('requirementType', requirementType);
  }
  if (keyword) {
    params.set('keyword', keyword);
  }
  const query = params.toString();
  return fetchJson<RequirementSummary[]>(`${API_BASE_URL}/requirements${query ? `?${query}` : ''}`, undefined, actorId);
}

export async function createTeam(payload: TeamUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/teams`, {
    method: 'POST',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

export async function updateTeam(teamId: number, payload: TeamUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/teams/${teamId}`, {
    method: 'PUT',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

export async function createProject(payload: ProjectUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/projects`, {
    method: 'POST',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

export async function updateProject(projectId: number, payload: ProjectUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/projects/${projectId}`, {
    method: 'PUT',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

export async function createIteration(payload: IterationUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/projects/iterations`, {
    method: 'POST',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

export async function updateIteration(iterationId: number, payload: IterationUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/projects/iterations/${iterationId}`, {
    method: 'PUT',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

export async function createRequirement(payload: RequirementUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/requirements`, {
    method: 'POST',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
}

export async function updateRequirement(requirementId: number, payload: RequirementUpsertPayload, actorId: number) {
  return fetchJson(`${API_BASE_URL}/requirements/${requirementId}`, {
    method: 'PUT',
    headers: buildJsonHeaders(actorId),
    body: JSON.stringify(payload)
  });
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

function buildJsonHeaders(actorId: number) {
  return {
    'Content-Type': 'application/json',
    'X-User-Id': String(actorId)
  };
}
