-- Bootstrap local/dev VENDOR_ADMIN.
-- Email: vendor.admin@gms.local
-- Temporary password: Vendor@12345  (change after first login)

INSERT INTO users (
    user_id,
    first_name,
    last_name,
    email,
    phone_number,
    password_hash,
    is_active,
    email_verified,
    platform_role,
    status,
    gym_id,
    created_at,
    updated_at
)
SELECT
    gen_random_uuid(),
    'Vendor',
    'Admin',
    'vendor.admin@gms.local',
    NULL,
    '$2a$10$nOQyiF81wFxjOo26hNCH/.dOYot0QKDnD9.WvA6T295RwmvP.3qte',
    TRUE,
    TRUE,
    'VENDOR_ADMIN',
    'ACTIVE',
    NULL,
    NOW(),
    NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'vendor.admin@gms.local'
);
