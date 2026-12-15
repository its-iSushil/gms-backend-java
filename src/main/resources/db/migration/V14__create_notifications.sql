-- In-app / email notification records for expiry and payment alerts.
-- unique_key prevents duplicate scheduled reminders.

CREATE TABLE notifications (
    notification_id   UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID         NOT NULL,
    branch_id         UUID,
    user_id           UUID,
    member_id         UUID,
    membership_id     UUID,
    notification_type VARCHAR(50)  NOT NULL,
    channel           VARCHAR(30)  NOT NULL DEFAULT 'IN_APP',
    title             VARCHAR(200) NOT NULL,
    message           TEXT         NOT NULL,
    unique_key        VARCHAR(255) NOT NULL,
    is_read           BOOLEAN      NOT NULL DEFAULT FALSE,
    sent_at           TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_notifications_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_notifications_branch
        FOREIGN KEY (branch_id) REFERENCES branches (branch_id),
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT fk_notifications_member
        FOREIGN KEY (member_id) REFERENCES members (member_id),
    CONSTRAINT fk_notifications_membership
        FOREIGN KEY (membership_id) REFERENCES member_memberships (membership_id),
    CONSTRAINT uq_notifications_unique_key
        UNIQUE (gym_id, unique_key),
    CONSTRAINT chk_notifications_type
        CHECK (notification_type IN (
            'MEMBERSHIP_EXPIRING',
            'MEMBERSHIP_EXPIRED',
            'PAYMENT_REMINDER',
            'PAYMENT_RECEIVED',
            'ATTENDANCE_DENIED',
            'GENERAL'
        )),
    CONSTRAINT chk_notifications_channel
        CHECK (channel IN ('IN_APP', 'EMAIL', 'SMS', 'WHATSAPP'))
);

CREATE INDEX idx_notifications_gym_id ON notifications (gym_id);
CREATE INDEX idx_notifications_user_id ON notifications (user_id);
CREATE INDEX idx_notifications_member_id ON notifications (member_id);
CREATE INDEX idx_notifications_is_read ON notifications (gym_id, user_id, is_read);
CREATE INDEX idx_notifications_type ON notifications (gym_id, notification_type);

CREATE TABLE notification_preferences (
    preference_id     UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID         NOT NULL,
    user_id           UUID         NOT NULL,
    reminder_days     INTEGER[]    NOT NULL DEFAULT ARRAY[7, 3, 1, 0],
    email_enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    in_app_enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    sms_enabled       BOOLEAN      NOT NULL DEFAULT FALSE,
    whatsapp_enabled  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_notification_preferences_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_notification_preferences_user
        FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT uq_notification_preferences_gym_user
        UNIQUE (gym_id, user_id)
);

CREATE INDEX idx_notification_preferences_gym_id ON notification_preferences (gym_id);
CREATE INDEX idx_notification_preferences_user_id ON notification_preferences (user_id);
