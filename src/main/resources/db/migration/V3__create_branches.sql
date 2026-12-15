-- Physical locations under a gym tenant.

CREATE TABLE branches (
    branch_id         UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID         NOT NULL,
    branch_name       VARCHAR(150) NOT NULL,
    branch_code       VARCHAR(50)  NOT NULL,
    email             VARCHAR(150),
    phone_number      VARCHAR(20),
    address           TEXT,
    city              VARCHAR(100),
    state             VARCHAR(100),
    pincode           VARCHAR(15),
    manager_user_id   UUID,
    opening_time      TIME,
    closing_time      TIME,
    status            VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_branches_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_branches_manager_user
        FOREIGN KEY (manager_user_id) REFERENCES users (user_id),
    CONSTRAINT uq_branches_gym_branch_code
        UNIQUE (gym_id, branch_code),
    CONSTRAINT chk_branches_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT chk_branches_hours
        CHECK (
            opening_time IS NULL
            OR closing_time IS NULL
            OR closing_time > opening_time
        )
);

CREATE INDEX idx_branches_gym_id ON branches (gym_id);
CREATE INDEX idx_branches_manager_user_id ON branches (manager_user_id);
CREATE INDEX idx_branches_status ON branches (gym_id, status);
