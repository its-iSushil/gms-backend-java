-- Public "Contact us" / new gym interest requests for vendor review.

CREATE TABLE contact_requests (
    request_id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_first_name    VARCHAR(100) NOT NULL,
    owner_last_name     VARCHAR(100) NOT NULL,
    owner_email         VARCHAR(150) NOT NULL,
    owner_phone         VARCHAR(20),
    owner_city          VARCHAR(100),
    owner_state         VARCHAR(100),
    owner_country       VARCHAR(100),
    gym_name            VARCHAR(200) NOT NULL,
    gym_address         TEXT,
    gym_city            VARCHAR(100),
    gym_state           VARCHAR(100),
    gym_phone           VARCHAR(20),
    gym_email           VARCHAR(150),
    status              VARCHAR(30)  NOT NULL DEFAULT 'NEW',
    notes               TEXT,
    rejection_reason    TEXT,
    handled_by          UUID,
    converted_gym_id    UUID,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_contact_requests_handled_by
        FOREIGN KEY (handled_by) REFERENCES users (user_id),
    CONSTRAINT fk_contact_requests_converted_gym
        FOREIGN KEY (converted_gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT chk_contact_requests_status
        CHECK (status IN ('NEW', 'IN_REVIEW', 'CONVERTED', 'REJECTED'))
);

CREATE INDEX idx_contact_requests_status ON contact_requests (status);
CREATE INDEX idx_contact_requests_owner_email ON contact_requests (owner_email);
CREATE INDEX idx_contact_requests_created_at ON contact_requests (created_at DESC);
CREATE INDEX idx_contact_requests_gym_name ON contact_requests (gym_name);
