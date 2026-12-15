-- Permission-based authorization (do not hardcode every check against role names).
-- Roles receive a set of permissions; services check permissions.

CREATE TABLE permissions (
    permission_id     UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    permission_code   VARCHAR(100) NOT NULL,
    description       TEXT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_permissions_code UNIQUE (permission_code)
);

CREATE TABLE role_permissions (
    role_permission_id UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    role              VARCHAR(30)  NOT NULL,
    permission_id     UUID         NOT NULL,

    CONSTRAINT fk_role_permissions_permission
        FOREIGN KEY (permission_id) REFERENCES permissions (permission_id),
    CONSTRAINT uq_role_permissions_role_permission
        UNIQUE (role, permission_id),
    CONSTRAINT chk_role_permissions_role
        CHECK (role IN ('OWNER', 'MANAGER', 'TRAINER', 'STAFF', 'MEMBER'))
);

CREATE INDEX idx_role_permissions_role ON role_permissions (role);

-- Seed core permissions for Phase 1.
INSERT INTO permissions (permission_code, description) VALUES
    ('BRANCH_CREATE', 'Create a new branch'),
    ('BRANCH_UPDATE', 'Update branch details'),
    ('BRANCH_VIEW', 'View branch details'),
    ('MANAGER_CREATE', 'Onboard a manager'),
    ('TRAINER_MANAGE', 'Create/update trainers'),
    ('TRAINER_VIEW', 'View trainers'),
    ('MEMBER_MANAGE', 'Register/update members'),
    ('MEMBER_VIEW', 'View members'),
    ('MEMBER_VIEW_ASSIGNED', 'View only assigned members'),
    ('TRAINER_ASSIGN', 'Assign trainers to members'),
    ('MEMBERSHIP_MANAGE', 'Create/renew/freeze memberships'),
    ('MEMBERSHIP_VIEW', 'View memberships'),
    ('PAYMENT_RECORD', 'Record payments'),
    ('PAYMENT_VIEW', 'View payment history'),
    ('ATTENDANCE_RECORD', 'Record check-in/check-out'),
    ('ATTENDANCE_VIEW', 'View attendance'),
    ('DASHBOARD_OWNER', 'View owner dashboard'),
    ('DASHBOARD_MANAGER', 'View manager dashboard'),
    ('DASHBOARD_TRAINER', 'View trainer dashboard'),
    ('DASHBOARD_STAFF', 'View staff dashboard'),
    ('DASHBOARD_MEMBER', 'View member portal'),
    ('PROFILE_VIEW_OWN', 'View own profile');

-- OWNER: full control
INSERT INTO role_permissions (role, permission_id)
SELECT 'OWNER', permission_id FROM permissions;

-- MANAGER: branch operations (no branch create / manager create)
INSERT INTO role_permissions (role, permission_id)
SELECT 'MANAGER', permission_id FROM permissions
WHERE permission_code IN (
    'BRANCH_VIEW', 'BRANCH_UPDATE',
    'TRAINER_MANAGE', 'TRAINER_VIEW',
    'MEMBER_MANAGE', 'MEMBER_VIEW', 'TRAINER_ASSIGN',
    'MEMBERSHIP_MANAGE', 'MEMBERSHIP_VIEW',
    'PAYMENT_RECORD', 'PAYMENT_VIEW',
    'ATTENDANCE_RECORD', 'ATTENDANCE_VIEW',
    'DASHBOARD_MANAGER', 'PROFILE_VIEW_OWN'
);

-- TRAINER: assigned members only
INSERT INTO role_permissions (role, permission_id)
SELECT 'TRAINER', permission_id FROM permissions
WHERE permission_code IN (
    'MEMBER_VIEW_ASSIGNED',
    'MEMBERSHIP_VIEW',
    'ATTENDANCE_VIEW',
    'DASHBOARD_TRAINER',
    'PROFILE_VIEW_OWN'
);

-- STAFF: operational (configurable later via this table)
INSERT INTO role_permissions (role, permission_id)
SELECT 'STAFF', permission_id FROM permissions
WHERE permission_code IN (
    'MEMBER_MANAGE', 'MEMBER_VIEW',
    'MEMBERSHIP_MANAGE', 'MEMBERSHIP_VIEW',
    'PAYMENT_RECORD', 'PAYMENT_VIEW',
    'ATTENDANCE_RECORD', 'ATTENDANCE_VIEW',
    'DASHBOARD_STAFF', 'PROFILE_VIEW_OWN'
);

-- MEMBER: own data
INSERT INTO role_permissions (role, permission_id)
SELECT 'MEMBER', permission_id FROM permissions
WHERE permission_code IN (
    'DASHBOARD_MEMBER',
    'PROFILE_VIEW_OWN',
    'MEMBERSHIP_VIEW',
    'PAYMENT_VIEW',
    'ATTENDANCE_VIEW'
);
