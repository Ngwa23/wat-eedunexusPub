-- =============================================================================
-- V19 — Direct video upload for the media gallery, alongside the existing
-- linked-video option. Takes priority over video_url when both are set.
-- =============================================================================
ALTER TABLE landing_media ADD COLUMN video_base64 text;
