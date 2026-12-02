-- V1__identity_projects.sql

-- 1. Users
CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_users_name
        CHECK (length(btrim(name)) > 0),

    CONSTRAINT chk_users_email_normalized
        CHECK (email = lower(btrim(email)))
);

-- Email comparison is case-insensitive and whitespace-safe.
CREATE UNIQUE INDEX uq_users_email_normalized
    ON users (lower(btrim(email)));


-- 2. Projects
CREATE TABLE projects (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_projects_name
        CHECK (length(btrim(name)) > 0)
);


-- 3. Project memberships
CREATE TABLE project_members (
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    joined_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_project_members
        PRIMARY KEY (project_id, user_id),

    CONSTRAINT fk_project_members_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_project_members_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_project_members_role
        CHECK (role IN ('OWNER', 'MEMBER'))
);

-- Helps find all projects belonging to a user.
CREATE INDEX idx_project_members_user_id
    ON project_members(user_id);
