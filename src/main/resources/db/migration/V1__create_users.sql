-- Authentication accounts (login identity).
-- Business roles live in gym_users / branch_users, not here.

CREATE TABLE users (
    user_id           UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name        VARCHAR(100) NOT NULL,
    last_name         VARCHAR(100) NOT NULL,
    email             VARCHAR(150) NOT NULL,
    phone_number      VARCHAR(20),
    password_hash     VARCHAR(255) NOT NULL,
    profile_image     TEXT,
    is_active         BOOLEAN      NOT NULL DEFAULT TRUE,
    email_verified    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE INDEX idx_users_phone_number ON users (phone_number);
CREATE INDEX idx_users_is_active ON users (is_active);
