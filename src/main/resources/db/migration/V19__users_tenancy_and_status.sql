-- Single-gym tenancy on users + platform roles + invite lifecycle status.

ALTER TABLE users
    ADD COLUMN gym_id UUID,
    ADD COLUMN platform_role VARCHAR(30),
    ADD COLUMN status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE';

ALTER TABLE users
    ALTER COLUMN password_hash DROP NOT NULL;

UPDATE users
SET status = 'ACTIVE'
WHERE status IS NULL OR status = '';

ALTER TABLE users
    ADD CONSTRAINT fk_users_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    ADD CONSTRAINT chk_users_platform_role
        CHECK (platform_role IS NULL OR platform_role IN ('VENDOR', 'VENDOR_ADMIN')),
    ADD CONSTRAINT chk_users_status
        CHECK (status IN ('INVITED', 'ACTIVE', 'DISABLED')),
    ADD CONSTRAINT chk_users_vendor_no_gym
        CHECK (
            (platform_role IS NOT NULL AND gym_id IS NULL)
            OR (platform_role IS NULL)
        ),
    ADD CONSTRAINT chk_users_active_requires_password
        CHECK (status <> 'ACTIVE' OR password_hash IS NOT NULL);

CREATE INDEX idx_users_gym_id ON users (gym_id);
CREATE INDEX idx_users_platform_role ON users (platform_role);
CREATE INDEX idx_users_status ON users (status);
