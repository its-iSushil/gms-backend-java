-- Temporary membership pauses. Expiry adjustment is a service-layer concern
-- driven by gym policy (extend end_date by freeze duration, etc.).

CREATE TABLE membership_freezes (
    freeze_id         UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID         NOT NULL,
    membership_id     UUID         NOT NULL,
    member_id         UUID         NOT NULL,
    start_date        DATE         NOT NULL,
    end_date          DATE,
    reason            TEXT,
    status            VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    created_by        UUID,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_membership_freezes_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_membership_freezes_membership
        FOREIGN KEY (membership_id) REFERENCES member_memberships (membership_id),
    CONSTRAINT fk_membership_freezes_member
        FOREIGN KEY (member_id) REFERENCES members (member_id),
    CONSTRAINT fk_membership_freezes_created_by
        FOREIGN KEY (created_by) REFERENCES users (user_id),
    CONSTRAINT chk_membership_freezes_dates
        CHECK (end_date IS NULL OR end_date >= start_date),
    CONSTRAINT chk_membership_freezes_status
        CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED'))
);

CREATE UNIQUE INDEX uq_membership_freezes_active
    ON membership_freezes (gym_id, membership_id)
    WHERE status = 'ACTIVE';

CREATE INDEX idx_membership_freezes_gym_id ON membership_freezes (gym_id);
CREATE INDEX idx_membership_freezes_membership_id ON membership_freezes (membership_id);
CREATE INDEX idx_membership_freezes_member_id ON membership_freezes (member_id);
