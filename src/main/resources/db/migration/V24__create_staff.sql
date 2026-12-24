-- Static staff roster (no login account).
-- Operational job role is separate from gym_users.app roles.

CREATE TABLE staff (
    staff_id        UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id          UUID         NOT NULL,
    branch_id       UUID         NOT NULL,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    phone_number    VARCHAR(20)  NOT NULL,
    email           VARCHAR(150),
    operation       VARCHAR(30)  NOT NULL,
    joining_date    DATE         NOT NULL DEFAULT CURRENT_DATE,
    status          VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    notes           TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_staff_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_staff_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT uq_staff_gym_phone
        UNIQUE (gym_id, phone_number),
    CONSTRAINT chk_staff_operation
        CHECK (operation IN (
            'RECEPTIONIST',
            'CLEANER',
            'HELPER',
            'SECURITY',
            'MAINTENANCE',
            'ACCOUNTANT',
            'WORKER',
            'OTHER'
        )),
    CONSTRAINT chk_staff_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_staff_gym_id ON staff (gym_id);
CREATE INDEX idx_staff_branch_id ON staff (branch_id);
CREATE INDEX idx_staff_status ON staff (gym_id, status);
CREATE INDEX idx_staff_operation ON staff (gym_id, operation);
CREATE INDEX idx_staff_name ON staff (gym_id, last_name, first_name);
