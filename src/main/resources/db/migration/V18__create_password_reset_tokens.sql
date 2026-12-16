-- Password reset tokens
-- This table is used to store the password reset tokens for the users

CREATE TABLE password_reset_tokens (
    id                      UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id                 UUID         NOT NULL,
    otp_hash                VARCHAR(64)  NOT NULL,
    reset_token_hash        VARCHAR(64),
    expires_at              TIMESTAMPTZ  NOT NULL,
    reset_token_expires_at  TIMESTAMPTZ,
    attempts                INT          NOT NULL DEFAULT 0,
    used                    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_password_reset_tokens_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE INDEX idx_password_reset_tokens_user_id
    ON password_reset_tokens (user_id);

CREATE INDEX idx_password_reset_tokens_otp_active
    ON password_reset_tokens (user_id, used, expires_at);

CREATE UNIQUE INDEX uq_password_reset_tokens_reset_token_hash
    ON password_reset_tokens (reset_token_hash)
    WHERE reset_token_hash IS NOT NULL;