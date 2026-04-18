export interface SessionActor {
  userId: number;
  username: string;
  displayName: string;
  teamName: string;
  roles: string;
}

export interface SessionUser extends SessionActor {
  permissions: string[];
}
