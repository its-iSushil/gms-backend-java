-- Single-use invite tokens (store hash only) for password setup.

CREATE TABLE invites (
    invite_id     UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID         NOT NULL,
    token_hash    VARCHAR(64)  NOT NULL,
    expires_at    TIMESTAMPTZ  NOT NULL,
    used_at       TIMESTAMPTZ,
    revoked_at    TIMESTAMPTZ,
    created_by    UUID,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_invites_user
        FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT fk_invites_created_by
        FOREIGN KEY (created_by) REFERENCES users (user_id),
    CONSTRAINT uq_invites_token_hash
        UNIQUE (token_hash)
);

CREATE INDEX idx_invites_user_id ON invites (user_id);
CREATE INDEX idx_invites_expires_at ON invites (expires_at);
CREATE INDEX idx_invites_user_active
    ON invites (user_id)
    WHERE used_at IS NULL AND revoked_at IS NULL;
