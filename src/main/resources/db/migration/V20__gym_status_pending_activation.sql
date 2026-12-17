-- Allow gyms awaiting owner invite acceptance.

ALTER TABLE gyms DROP CONSTRAINT IF EXISTS chk_gyms_status;

ALTER TABLE gyms
    ADD CONSTRAINT chk_gyms_status
        CHECK (status IN ('PENDING_OWNER_ACTIVATION', 'ACTIVE', 'SUSPENDED'));
