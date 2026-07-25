-- Extra schools (beyond a user's own home school_id) a SUPERADMIN has granted them visibility
-- into, so they can switch between schools at login without being promoted to SUPERADMIN.
-- CSV of school ids, e.g. "3,5,7" — mirrors the existing users.permissions column's format.
ALTER TABLE users ADD COLUMN granted_school_ids VARCHAR(500);
