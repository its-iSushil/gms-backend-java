-- SaaS billing for gym owners (your product plans).
-- Separate from gym customer memberships (member_memberships).

CREATE TABLE gym_subscription_plans (
    saas_plan_id      UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_code         VARCHAR(50)    NOT NULL,
    plan_name         VARCHAR(150)   NOT NULL,
    max_branches      INTEGER,
    max_members       INTEGER,
    price_monthly     NUMERIC(12, 2) NOT NULL,
    price_yearly      NUMERIC(12, 2),
    description       TEXT,
    is_active         BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_gym_subscription_plans_code
        UNIQUE (plan_code),
    CONSTRAINT chk_gym_subscription_plans_price
        CHECK (price_monthly >= 0 AND (price_yearly IS NULL OR price_yearly >= 0))
);

CREATE TABLE gym_subscriptions (
    subscription_id   UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    gym_id            UUID           NOT NULL,
    saas_plan_id      UUID           NOT NULL,
    billing_cycle     VARCHAR(20)    NOT NULL,
    start_date        DATE           NOT NULL,
    end_date          DATE,
    status            VARCHAR(30)    NOT NULL DEFAULT 'ACTIVE',
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_gym_subscriptions_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (gym_id),
    CONSTRAINT fk_gym_subscriptions_plan
        FOREIGN KEY (saas_plan_id) REFERENCES gym_subscription_plans (saas_plan_id),
    CONSTRAINT chk_gym_subscriptions_billing_cycle
        CHECK (billing_cycle IN ('MONTHLY', 'YEARLY')),
    CONSTRAINT chk_gym_subscriptions_status
        CHECK (status IN ('ACTIVE', 'PAST_DUE', 'CANCELLED', 'EXPIRED')),
    CONSTRAINT chk_gym_subscriptions_dates
        CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE INDEX idx_gym_subscriptions_gym_id ON gym_subscriptions (gym_id);
CREATE INDEX idx_gym_subscriptions_status ON gym_subscriptions (status);
CREATE INDEX idx_gym_subscriptions_end_date ON gym_subscriptions (end_date);
