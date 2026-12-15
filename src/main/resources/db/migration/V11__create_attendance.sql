-- Daily check-in / check-out with membership validation outcome.
-- entry_status ALLOWED or DENIED; denied visits still leave an audit trail.

CREATE TABLE attendance (
    attendance_id     UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID         NOT NULL,
    branch_id         UUID         NOT NULL,
    member_id         UUID         NOT NULL,
    membership_id     UUID,
    check_in_time     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    check_out_time    TIMESTAMPTZ,
    attendance_date   DATE         NOT NULL DEFAULT CURRENT_DATE,
    entry_status      VARCHAR(30)  NOT NULL,
    recorded_by       UUID,
    remarks           TEXT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_attendance_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_attendance_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT fk_attendance_member
        FOREIGN KEY (member_id) REFERENCES members (member_id),
    CONSTRAINT fk_attendance_membership
        FOREIGN KEY (membership_id) REFERENCES member_memberships (membership_id),
    CONSTRAINT fk_attendance_recorded_by
        FOREIGN KEY (recorded_by) REFERENCES users (user_id),
    CONSTRAINT chk_attendance_entry_status
        CHECK (entry_status IN ('ALLOWED', 'DENIED')),
    CONSTRAINT chk_attendance_check_out
        CHECK (
            check_out_time IS NULL
            OR check_out_time >= check_in_time
        )
);

-- One open (not yet checked-out) allowed visit per member/branch/day.
CREATE UNIQUE INDEX uq_attendance_open_check_in
    ON attendance (gym_id, branch_id, member_id, attendance_date)
    WHERE entry_status = 'ALLOWED' AND check_out_time IS NULL;

CREATE INDEX idx_attendance_gym_id ON attendance (gym_id);
CREATE INDEX idx_attendance_branch_id ON attendance (branch_id);
CREATE INDEX idx_attendance_member_id ON attendance (member_id);
CREATE INDEX idx_attendance_membership_id ON attendance (membership_id);
CREATE INDEX idx_attendance_date ON attendance (gym_id, attendance_date);
CREATE INDEX idx_attendance_entry_status ON attendance (gym_id, entry_status);
CREATE INDEX idx_attendance_branch_date ON attendance (gym_id, branch_id, attendance_date);
