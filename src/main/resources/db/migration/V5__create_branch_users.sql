-- Branch-level assignments for managers, trainers, and staff.
-- Prefer this over relying only on branches.manager_user_id.

CREATE TABLE branch_users (
    branch_user_id    UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID         NOT NULL,
    branch_id         UUID         NOT NULL,
    user_id           UUID         NOT NULL,
    role              VARCHAR(30)  NOT NULL,
    assigned_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    is_active         BOOLEAN      NOT NULL DEFAULT TRUE,
    effective_from    DATE,
    effective_to      DATE,

    CONSTRAINT fk_branch_users_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_branch_users_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT fk_branch_users_user
        FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT chk_branch_users_role
        CHECK (role IN ('MANAGER', 'TRAINER', 'STAFF')),
    CONSTRAINT chk_branch_users_effective_dates
        CHECK (
            effective_from IS NULL
            OR effective_to IS NULL
            OR effective_to >= effective_from
        )
);

-- One active assignment per user/role/branch within a gym.
CREATE UNIQUE INDEX uq_branch_users_active_assignment
    ON branch_users (gym_id, branch_id, user_id, role)
    WHERE is_active = TRUE;

CREATE INDEX idx_branch_users_gym_id ON branch_users (gym_id);
CREATE INDEX idx_branch_users_branch_id ON branch_users (branch_id);
CREATE INDEX idx_branch_users_user_id ON branch_users (user_id);
CREATE INDEX idx_branch_users_active ON branch_users (gym_id, branch_id, is_active);
