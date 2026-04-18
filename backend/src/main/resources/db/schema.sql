PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS team (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    team_code TEXT NOT NULL UNIQUE,
    team_name TEXT NOT NULL,
    description TEXT,
    deleted INTEGER NOT NULL DEFAULT 0 CHECK (deleted IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS role (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    role_code TEXT NOT NULL UNIQUE,
    role_name TEXT NOT NULL,
    description TEXT,
    deleted INTEGER NOT NULL DEFAULT 0 CHECK (deleted IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    display_name TEXT NOT NULL,
    email TEXT,
    ding_talk_user_id TEXT,
    primary_team_id INTEGER,
    enabled INTEGER NOT NULL DEFAULT 1 CHECK (enabled IN (0, 1)),
    deleted INTEGER NOT NULL DEFAULT 0 CHECK (deleted IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (primary_team_id) REFERENCES team (id)
);

CREATE TABLE IF NOT EXISTS user_team (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    team_id INTEGER NOT NULL,
    is_primary INTEGER NOT NULL DEFAULT 0 CHECK (is_primary IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, team_id),
    FOREIGN KEY (user_id) REFERENCES user (id),
    FOREIGN KEY (team_id) REFERENCES team (id)
);

CREATE TABLE IF NOT EXISTS user_role (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    role_id INTEGER NOT NULL,
    team_id INTEGER,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, role_id, team_id),
    FOREIGN KEY (user_id) REFERENCES user (id),
    FOREIGN KEY (role_id) REFERENCES role (id),
    FOREIGN KEY (team_id) REFERENCES team (id)
);

CREATE TABLE IF NOT EXISTS project (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    project_code TEXT NOT NULL UNIQUE,
    project_name TEXT NOT NULL,
    team_id INTEGER,
    owner_user_id INTEGER,
    project_type TEXT NOT NULL DEFAULT 'PRODUCT',
    status TEXT NOT NULL DEFAULT 'ACTIVE',
    description TEXT,
    planned_start_date TEXT,
    planned_end_date TEXT,
    actual_start_date TEXT,
    actual_end_date TEXT,
    deleted INTEGER NOT NULL DEFAULT 0 CHECK (deleted IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES team (id),
    FOREIGN KEY (owner_user_id) REFERENCES user (id)
);

CREATE TABLE IF NOT EXISTS iteration (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    project_id INTEGER NOT NULL,
    iteration_code TEXT NOT NULL UNIQUE,
    iteration_name TEXT NOT NULL,
    iteration_type TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'PLANNED',
    owner_user_id INTEGER,
    planned_start_date TEXT NOT NULL,
    planned_end_date TEXT NOT NULL,
    actual_start_date TEXT,
    actual_end_date TEXT,
    delay_reason TEXT,
    description TEXT,
    deleted INTEGER NOT NULL DEFAULT 0 CHECK (deleted IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES project (id),
    FOREIGN KEY (owner_user_id) REFERENCES user (id),
    CHECK (planned_end_date >= planned_start_date)
);

CREATE TABLE IF NOT EXISTS requirement (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    requirement_no TEXT NOT NULL UNIQUE,
    project_id INTEGER NOT NULL,
    iteration_id INTEGER NOT NULL,
    requirement_type TEXT NOT NULL,
    workflow_type TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    proposer_user_id INTEGER,
    owner_user_id INTEGER,
    current_phase TEXT NOT NULL DEFAULT 'CREATED',
    status TEXT NOT NULL DEFAULT 'CREATED',
    priority INTEGER NOT NULL DEFAULT 3,
    estimated_hours NUMERIC NOT NULL DEFAULT 0 CHECK (estimated_hours >= 0),
    actual_hours NUMERIC NOT NULL DEFAULT 0 CHECK (actual_hours >= 0),
    planned_start_time TEXT,
    planned_end_time TEXT,
    actual_start_time TEXT,
    actual_end_time TEXT,
    acceptance_result TEXT,
    deleted INTEGER NOT NULL DEFAULT 0 CHECK (deleted IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES project (id),
    FOREIGN KEY (iteration_id) REFERENCES iteration (id),
    FOREIGN KEY (proposer_user_id) REFERENCES user (id),
    FOREIGN KEY (owner_user_id) REFERENCES user (id)
);

CREATE TABLE IF NOT EXISTS task (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    requirement_id INTEGER NOT NULL,
    parent_task_id INTEGER,
    project_id INTEGER NOT NULL,
    iteration_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    task_type TEXT NOT NULL,
    phase TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'TODO',
    priority INTEGER NOT NULL DEFAULT 3,
    assignee_user_id INTEGER NOT NULL,
    reporter_user_id INTEGER,
    reviewer_user_id INTEGER,
    estimated_hours NUMERIC NOT NULL DEFAULT 0 CHECK (estimated_hours >= 0),
    actual_hours NUMERIC CHECK (actual_hours IS NULL OR actual_hours >= 0),
    planned_start_time TEXT NOT NULL,
    planned_end_time TEXT NOT NULL,
    actual_start_time TEXT,
    actual_end_time TEXT,
    overdue_flag INTEGER NOT NULL DEFAULT 0 CHECK (overdue_flag IN (0, 1)),
    delay_reason TEXT,
    source_system TEXT,
    external_id TEXT,
    deleted INTEGER NOT NULL DEFAULT 0 CHECK (deleted IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (requirement_id) REFERENCES requirement (id),
    FOREIGN KEY (parent_task_id) REFERENCES task (id),
    FOREIGN KEY (project_id) REFERENCES project (id),
    FOREIGN KEY (iteration_id) REFERENCES iteration (id),
    FOREIGN KEY (assignee_user_id) REFERENCES user (id),
    FOREIGN KEY (reporter_user_id) REFERENCES user (id),
    FOREIGN KEY (reviewer_user_id) REFERENCES user (id),
    CHECK (planned_end_time >= planned_start_time)
);

CREATE TABLE IF NOT EXISTS comment_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    entity_type TEXT NOT NULL,
    entity_id INTEGER NOT NULL,
    requirement_id INTEGER,
    task_id INTEGER,
    action_type TEXT NOT NULL,
    comment_type TEXT NOT NULL DEFAULT 'SYSTEM',
    operator_user_id INTEGER NOT NULL,
    content TEXT,
    meta_json TEXT,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (operator_user_id) REFERENCES user (id),
    FOREIGN KEY (requirement_id) REFERENCES requirement (id),
    FOREIGN KEY (task_id) REFERENCES task (id)
);

CREATE TABLE IF NOT EXISTS notification_config (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    config_name TEXT NOT NULL,
    channel TEXT NOT NULL,
    reminder_level TEXT NOT NULL,
    offset_unit TEXT NOT NULL,
    offset_value INTEGER NOT NULL DEFAULT 1,
    repeat_enabled INTEGER NOT NULL DEFAULT 0 CHECK (repeat_enabled IN (0, 1)),
    repeat_interval_minutes INTEGER,
    scope_type TEXT NOT NULL DEFAULT 'ALL',
    scope_ref_id INTEGER,
    target_type TEXT NOT NULL DEFAULT 'TASK',
    enabled INTEGER NOT NULL DEFAULT 1 CHECK (enabled IN (0, 1)),
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS import_batch (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    source_system TEXT NOT NULL,
    batch_no TEXT NOT NULL UNIQUE,
    file_name TEXT,
    status TEXT NOT NULL DEFAULT 'PENDING',
    total_count INTEGER NOT NULL DEFAULT 0,
    success_count INTEGER NOT NULL DEFAULT 0,
    failure_count INTEGER NOT NULL DEFAULT 0,
    operator_user_id INTEGER,
    error_message TEXT,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (operator_user_id) REFERENCES user (id)
);

CREATE INDEX IF NOT EXISTS idx_user_primary_team ON user (primary_team_id, enabled, deleted);
CREATE INDEX IF NOT EXISTS idx_user_team_user ON user_team (user_id, team_id);
CREATE INDEX IF NOT EXISTS idx_user_role_user ON user_role (user_id, role_id, team_id);
CREATE INDEX IF NOT EXISTS idx_project_team_status ON project (team_id, status, deleted);
CREATE INDEX IF NOT EXISTS idx_iteration_project_status ON iteration (project_id, iteration_type, status, deleted);
CREATE INDEX IF NOT EXISTS idx_requirement_iteration_status ON requirement (iteration_id, requirement_type, status, deleted);
CREATE INDEX IF NOT EXISTS idx_requirement_owner ON requirement (owner_user_id, status, deleted);
CREATE INDEX IF NOT EXISTS idx_task_requirement ON task (requirement_id, status, deleted);
CREATE INDEX IF NOT EXISTS idx_task_iteration ON task (iteration_id, task_type, status, deleted);
CREATE INDEX IF NOT EXISTS idx_task_assignee_schedule ON task (assignee_user_id, planned_start_time, planned_end_time, status, deleted);
CREATE INDEX IF NOT EXISTS idx_task_external_ref ON task (source_system, external_id);
CREATE INDEX IF NOT EXISTS idx_comment_entity_time ON comment_log (entity_type, entity_id, created_at);
