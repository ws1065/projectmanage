import type { BurndownPayload, RequirementLifecyclePayload, ScopeType, TeamLoadSnapshot } from '../types/report';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchBurndownReport(scopeType: ScopeType): Promise<BurndownPayload> {
  return fetchJson<BurndownPayload>(`${API_BASE_URL}/reports/burndown?scopeType=${scopeType}`);
}

export async function fetchRequirementLifecycle(requirementId: number): Promise<RequirementLifecyclePayload> {
  return fetchJson<RequirementLifecyclePayload>(`${API_BASE_URL}/requirements/${requirementId}/lifecycle`);
}

export async function fetchTeamLoad(scopeType: ScopeType, teamCode: string): Promise<TeamLoadSnapshot> {
  const params = new URLSearchParams({
    scopeType,
    teamCode
  });
  return fetchJson<TeamLoadSnapshot>(`${API_BASE_URL}/reports/team-load?${params.toString()}`);
}

async function fetchJson<T>(url: string): Promise<T> {
  const response = await fetch(url, {
    headers: {
      Accept: 'application/json'
    }
  });

  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || `请求失败: ${response.status}`);
  }

  return response.json() as Promise<T>;
}
