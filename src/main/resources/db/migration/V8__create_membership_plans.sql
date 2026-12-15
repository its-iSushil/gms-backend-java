-- Packages offered by the gym (or a specific branch).
-- branch_id NULL = gym-wide plan available across branches.

CREATE TABLE membership_plans (
    plan_id           UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID           NOT NULL,
    branch_id         UUID,
    plan_name         VARCHAR(150)   NOT NULL,
    duration_value    INTEGER        NOT NULL,
    duration_unit     VARCHAR(20)    NOT NULL,
    price             NUMERIC(12, 2) NOT NULL,
    description       TEXT,
    is_active         BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_membership_plans_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_membership_plans_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT chk_membership_plans_duration_value
        CHECK (duration_value > 0),
    CONSTRAINT chk_membership_plans_duration_unit
        CHECK (duration_unit IN ('DAYS', 'MONTHS', 'YEARS')),
    CONSTRAINT chk_membership_plans_price
        CHECK (price >= 0)
);

CREATE INDEX idx_membership_plans_gym_id ON membership_plans (gym_id);
CREATE INDEX idx_membership_plans_branch_id ON membership_plans (branch_id);
CREATE INDEX idx_membership_plans_active ON membership_plans (gym_id, is_active);
