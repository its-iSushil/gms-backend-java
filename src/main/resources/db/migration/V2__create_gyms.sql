-- Tenant root. Every business table should reference gym_id.

CREATE TABLE gyms (
    gym_id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_name          VARCHAR(200) NOT NULL,
    owner_user_id     UUID         NOT NULL,
    email             VARCHAR(150) NOT NULL,
    phone_number      VARCHAR(20),
    address           TEXT,
    city              VARCHAR(100),
    state             VARCHAR(100),
    country           VARCHAR(100),
    pincode           VARCHAR(15),
    logo_url          TEXT,
    status            VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_gyms_owner_user
        FOREIGN KEY (owner_user_id) REFERENCES users (user_id),
    CONSTRAINT chk_gyms_status
        CHECK (status IN ('ACTIVE', 'SUSPENDED'))
);

CREATE INDEX idx_gyms_owner_user_id ON gyms (owner_user_id);
CREATE INDEX idx_gyms_status ON gyms (status);
CREATE INDEX idx_gyms_email ON gyms (email);
