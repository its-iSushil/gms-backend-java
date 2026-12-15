-- Payment transactions against a membership.
-- paidAmount / pendingAmount / paymentStatus are derived in the service layer:
--   paidAmount     = SUM(amount) WHERE payment_status = 'SUCCESS'
--   pendingAmount  = final_amount - paidAmount
--   paymentStatus  = UNPAID | PARTIALLY_PAID | PAID

CREATE TABLE payments (
    payment_id              UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id                  UUID           NOT NULL,
    branch_id               UUID           NOT NULL,
    membership_id           UUID           NOT NULL,
    member_id               UUID           NOT NULL,
    amount                  NUMERIC(12, 2) NOT NULL,
    payment_method          VARCHAR(30)    NOT NULL,
    payment_date            TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    transaction_reference   VARCHAR(150),
    payment_status          VARCHAR(30)    NOT NULL DEFAULT 'SUCCESS',
    received_by             UUID,
    remarks                 TEXT,
    created_at              TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_payments_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_payments_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT fk_payments_membership
        FOREIGN KEY (membership_id) REFERENCES member_memberships (membership_id),
    CONSTRAINT fk_payments_member
        FOREIGN KEY (member_id) REFERENCES members (member_id),
    CONSTRAINT fk_payments_received_by
        FOREIGN KEY (received_by) REFERENCES users (user_id),
    CONSTRAINT chk_payments_amount
        CHECK (amount > 0),
    CONSTRAINT chk_payments_method
        CHECK (payment_method IN ('CASH', 'UPI', 'CARD', 'BANK')),
    CONSTRAINT chk_payments_status
        CHECK (payment_status IN ('SUCCESS', 'FAILED', 'REFUNDED'))
);

CREATE INDEX idx_payments_gym_id ON payments (gym_id);
CREATE INDEX idx_payments_branch_id ON payments (branch_id);
CREATE INDEX idx_payments_membership_id ON payments (membership_id);
CREATE INDEX idx_payments_member_id ON payments (member_id);
CREATE INDEX idx_payments_payment_date ON payments (gym_id, payment_date);
CREATE INDEX idx_payments_status ON payments (gym_id, payment_status);
CREATE INDEX idx_payments_received_by ON payments (received_by);
