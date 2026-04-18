import type { ProjectOverview, RequirementSummary, TeamOverview } from '../types/management';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

export async function fetchTeamOverview(): Promise<TeamOverview[]> {
  return fetchJson<TeamOverview[]>(`${API_BASE_URL}/teams/overview`);
}

export async function fetchProjectOverview(): Promise<ProjectOverview[]> {
  return fetchJson<ProjectOverview[]>(`${API_BASE_URL}/projects/overview`);
}

export async function fetchRequirementSummaries(requirementType?: string, keyword?: string): Promise<RequirementSummary[]> {
  const params = new URLSearchParams();
  if (requirementType) {
    params.set('requirementType', requirementType);
  }
  if (keyword) {
    params.set('keyword', keyword);
  }
  const query = params.toString();
  return fetchJson<RequirementSummary[]>(`${API_BASE_URL}/requirements${query ? `?${query}` : ''}`);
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
