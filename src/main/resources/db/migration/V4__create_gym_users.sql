-- Maps a login account to a gym tenant and role.
-- One role per user per gym in V1 (unique on gym_id + user_id).

CREATE TABLE gym_users (
    gym_user_id       UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID         NOT NULL,
    user_id           UUID         NOT NULL,
    role              VARCHAR(30)  NOT NULL,
    status            VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    joined_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_gym_users_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_gym_users_user
        FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT uq_gym_users_gym_user
        UNIQUE (gym_id, user_id),
    CONSTRAINT chk_gym_users_role
        CHECK (role IN ('OWNER', 'MANAGER', 'TRAINER', 'STAFF', 'MEMBER')),
    CONSTRAINT chk_gym_users_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_gym_users_gym_id ON gym_users (gym_id);
CREATE INDEX idx_gym_users_user_id ON gym_users (user_id);
CREATE INDEX idx_gym_users_gym_role ON gym_users (gym_id, role);
CREATE INDEX idx_gym_users_status ON gym_users (gym_id, status);
