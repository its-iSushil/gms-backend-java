-- Actual membership subscriptions purchased by members.
-- Renewals create a NEW row — never overwrite history.
-- Do NOT store paid_amount / pending_amount here; derive from payments.

CREATE TABLE member_memberships (
    membership_id     UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID           NOT NULL,
    branch_id         UUID           NOT NULL,
    member_id         UUID           NOT NULL,
    plan_id           UUID           NOT NULL,
    trainer_id        UUID,
    start_date        DATE           NOT NULL,
    end_date          DATE           NOT NULL,
    total_amount      NUMERIC(12, 2) NOT NULL,
    discount_amount   NUMERIC(12, 2) NOT NULL DEFAULT 0,
    final_amount      NUMERIC(12, 2) NOT NULL,
    status            VARCHAR(30)    NOT NULL DEFAULT 'ACTIVE',
    created_by        UUID,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_member_memberships_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_member_memberships_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT fk_member_memberships_member
        FOREIGN KEY (member_id) REFERENCES members (member_id),
    CONSTRAINT fk_member_memberships_plan
        FOREIGN KEY (plan_id) REFERENCES membership_plans (plan_id),
    CONSTRAINT fk_member_memberships_trainer
        FOREIGN KEY (trainer_id) REFERENCES trainers (trainer_id),
    CONSTRAINT fk_member_memberships_created_by
        FOREIGN KEY (created_by) REFERENCES users (user_id),
    CONSTRAINT chk_member_memberships_dates
        CHECK (end_date >= start_date),
    CONSTRAINT chk_member_memberships_amounts
        CHECK (
            total_amount >= 0
            AND discount_amount >= 0
            AND final_amount >= 0
            AND final_amount = total_amount - discount_amount
        ),
    CONSTRAINT chk_member_memberships_status
        CHECK (status IN ('ACTIVE', 'EXPIRED', 'CANCELLED', 'FROZEN'))
);

CREATE INDEX idx_member_memberships_gym_id ON member_memberships (gym_id);
CREATE INDEX idx_member_memberships_branch_id ON member_memberships (branch_id);
CREATE INDEX idx_member_memberships_member_id ON member_memberships (member_id);
CREATE INDEX idx_member_memberships_plan_id ON member_memberships (plan_id);
CREATE INDEX idx_member_memberships_trainer_id ON member_memberships (trainer_id);
CREATE INDEX idx_member_memberships_status ON member_memberships (gym_id, status);
CREATE INDEX idx_member_memberships_end_date ON member_memberships (gym_id, end_date);
CREATE INDEX idx_member_memberships_active_window
    ON member_memberships (gym_id, branch_id, member_id, start_date, end_date)
    WHERE status = 'ACTIVE';
