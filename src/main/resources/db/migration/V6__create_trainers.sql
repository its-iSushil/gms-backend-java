-- Trainer business profile (separate from users login account).
-- Created before members because members.assigned_trainer_id references this.

CREATE TABLE trainers (
    trainer_id          UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id              UUID           NOT NULL,
    branch_id           UUID           NOT NULL,
    user_id             UUID,
    specialization      VARCHAR(150),
    experience_years    INTEGER,
    certification       TEXT,
    joining_date        DATE,
    salary              NUMERIC(12, 2),
    employment_status   VARCHAR(30)    NOT NULL DEFAULT 'ACTIVE',
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_trainers_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_trainers_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT fk_trainers_user
        FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT uq_trainers_gym_user
        UNIQUE (gym_id, user_id),
    CONSTRAINT chk_trainers_employment_status
        CHECK (employment_status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT chk_trainers_experience_years
        CHECK (experience_years IS NULL OR experience_years >= 0),
    CONSTRAINT chk_trainers_salary
        CHECK (salary IS NULL OR salary >= 0)
);

CREATE INDEX idx_trainers_gym_id ON trainers (gym_id);
CREATE INDEX idx_trainers_branch_id ON trainers (branch_id);
CREATE INDEX idx_trainers_user_id ON trainers (user_id);
CREATE INDEX idx_trainers_status ON trainers (gym_id, employment_status);
