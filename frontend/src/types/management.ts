export interface TeamMember {
  userId: number;
  displayName: string;
  email: string;
  roles: string;
}

export interface TeamOverview {
  teamId: number;
  teamCode: string;
  teamName: string;
  description?: string;
  memberCount: number;
  activeProjectCount: number;
  members: TeamMember[];
}

export interface IterationSummary {
  iterationId: number;
  iterationCode: string;
  iterationName: string;
  iterationType: string;
  status: string;
  plannedStartDate: string;
  plannedEndDate: string;
}

export interface ProjectOverview {
  projectId: number;
  projectCode: string;
  projectName: string;
  projectType: string;
  status: string;
  teamName: string;
  owner: string;
  requirementCount: number;
  iterations: IterationSummary[];
}

export interface RequirementSummary {
  requirementId: number;
  requirementNo: string;
  title: string;
  requirementType: string;
  currentPhase: string;
  status: string;
  projectName: string;
  iterationName: string;
  owner: string;
  estimatedHours: number;
  actualHours: number;
  delayedTaskCount: number;
  plannedEndTime: string;
}

export interface TeamUpsertPayload {
  id?: number;
  teamCode: string;
  teamName: string;
  description?: string;
}

export interface ProjectUpsertPayload {
  id?: number;
  projectCode: string;
  projectName: string;
  teamId: number;
  ownerUserId?: number;
  projectType: string;
  status: string;
  description?: string;
  plannedStartDate: string;
  plannedEndDate: string;
}

export interface IterationUpsertPayload {
  id?: number;
  projectId: number;
  iterationCode: string;
  iterationName: string;
  iterationType: string;
  status: string;
  ownerUserId?: number;
  plannedStartDate: string;
  plannedEndDate: string;
  description?: string;
}

export interface RequirementUpsertPayload {
  id?: number;
  projectId: number;
  iterationId: number;
  requirementType: string;
  title: string;
  description?: string;
  ownerUserId?: number;
  currentPhase: string;
  status: string;
  priority: number;
  plannedStartTime: string;
  plannedEndTime: string;
}
