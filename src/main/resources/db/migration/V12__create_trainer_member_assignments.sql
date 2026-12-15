-- Historical trainer ↔ member assignments.
-- members.assigned_trainer_id holds the current trainer; this table keeps history.

CREATE TABLE trainer_member_assignments (
    assignment_id     UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID         NOT NULL,
    branch_id         UUID         NOT NULL,
    trainer_id        UUID         NOT NULL,
    member_id         UUID         NOT NULL,
    assigned_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    unassigned_at     TIMESTAMPTZ,
    is_active         BOOLEAN      NOT NULL DEFAULT TRUE,
    assigned_by       UUID,
    remarks           TEXT,

    CONSTRAINT fk_tma_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_tma_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT fk_tma_trainer
        FOREIGN KEY (trainer_id) REFERENCES trainers (trainer_id),
    CONSTRAINT fk_tma_member
        FOREIGN KEY (member_id) REFERENCES members (member_id),
    CONSTRAINT fk_tma_assigned_by
        FOREIGN KEY (assigned_by) REFERENCES users (user_id),
    CONSTRAINT chk_tma_unassigned
        CHECK (
            unassigned_at IS NULL
            OR unassigned_at >= assigned_at
        )
);

CREATE UNIQUE INDEX uq_tma_active_member
    ON trainer_member_assignments (gym_id, member_id)
    WHERE is_active = TRUE;

CREATE INDEX idx_tma_gym_id ON trainer_member_assignments (gym_id);
CREATE INDEX idx_tma_trainer_id ON trainer_member_assignments (trainer_id);
CREATE INDEX idx_tma_member_id ON trainer_member_assignments (member_id);
CREATE INDEX idx_tma_active ON trainer_member_assignments (gym_id, is_active);
