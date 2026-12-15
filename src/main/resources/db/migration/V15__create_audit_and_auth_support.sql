-- Audit trail for important business mutations.
CREATE TABLE audit_logs (
    audit_id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID,
    branch_id         UUID,
    actor_user_id     UUID,
    entity_type       VARCHAR(50)  NOT NULL,
    entity_id         UUID,
    action            VARCHAR(50)  NOT NULL,
    old_values        JSONB,
    new_values        JSONB,
    ip_address        VARCHAR(45),
    user_agent        TEXT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_audit_logs_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_audit_logs_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT fk_audit_logs_actor
        FOREIGN KEY (actor_user_id) REFERENCES users (user_id)
);

CREATE INDEX idx_audit_logs_gym_id ON audit_logs (gym_id);
CREATE INDEX idx_audit_logs_actor ON audit_logs (actor_user_id);
CREATE INDEX idx_audit_logs_entity ON audit_logs (entity_type, entity_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs (created_at);

-- JWT refresh-token store.
CREATE TABLE refresh_tokens (
    token_id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id           UUID         NOT NULL,
    token_hash        VARCHAR(255) NOT NULL,
    expires_at        TIMESTAMPTZ  NOT NULL,
    revoked           BOOLEAN      NOT NULL DEFAULT FALSE,
    revoked_at        TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT uq_refresh_tokens_token_hash
        UNIQUE (token_hash)
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens (expires_at);
CREATE INDEX idx_refresh_tokens_active
    ON refresh_tokens (user_id, revoked, expires_at);
