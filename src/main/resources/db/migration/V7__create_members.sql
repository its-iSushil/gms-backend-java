-- Gym member business profile.
-- user_id is nullable until the member creates/links a login account.

CREATE TABLE members (
    member_id                 UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id                    UUID         NOT NULL,
    branch_id                 UUID         NOT NULL,
    user_id                   UUID,
    first_name                VARCHAR(100) NOT NULL,
    last_name                 VARCHAR(100) NOT NULL,
    email                     VARCHAR(150),
    phone_number              VARCHAR(20)  NOT NULL,
    gender                    VARCHAR(20),
    date_of_birth             DATE,
    city                      VARCHAR(100),
    address                   TEXT,
    emergency_contact_name    VARCHAR(150),
    emergency_contact_number  VARCHAR(20),
    assigned_trainer_id       UUID,
    joining_date              DATE         NOT NULL DEFAULT CURRENT_DATE,
    status                    VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    created_at                TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at                TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_members_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_members_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT fk_members_user
        FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT fk_members_assigned_trainer
        FOREIGN KEY (assigned_trainer_id) REFERENCES trainers (trainer_id),
    CONSTRAINT uq_members_gym_user
        UNIQUE (gym_id, user_id),
    CONSTRAINT chk_members_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT chk_members_gender
        CHECK (
            gender IS NULL
            OR gender IN ('MALE', 'FEMALE', 'OTHER', 'PREFER_NOT_TO_SAY')
        )
);

CREATE INDEX idx_members_gym_id ON members (gym_id);
CREATE INDEX idx_members_branch_id ON members (branch_id);
CREATE INDEX idx_members_user_id ON members (user_id);
CREATE INDEX idx_members_assigned_trainer_id ON members (assigned_trainer_id);
CREATE INDEX idx_members_phone_number ON members (gym_id, phone_number);
CREATE INDEX idx_members_email ON members (gym_id, email);
CREATE INDEX idx_members_status ON members (gym_id, status);
CREATE INDEX idx_members_name ON members (gym_id, last_name, first_name);
