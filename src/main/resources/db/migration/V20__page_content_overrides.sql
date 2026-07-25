-- =============================================================================
-- V20 — Generic SUPERADMIN content overrides for every data-i18n text block and
-- data-editimg photo on the public site (index.html) and login page
-- (login.html), superseding the two special-cased columns this started as
-- (landing_content.hero_badge_text / about_photo_base64 — see V16/V17). Their
-- existing values are carried over as overrides for keys "hero.badge" (TEXT)
-- and "principal" (IMAGE) before those columns are dropped.
-- =============================================================================
CREATE TABLE page_content_overrides (
    content_key    varchar(100) PRIMARY KEY,
    content_type   varchar(10) NOT NULL,
    content_value  text
);

ALTER TABLE page_content_overrides ADD CONSTRAINT page_content_overrides_type_check
    CHECK (content_type IN ('TEXT', 'IMAGE'));

INSERT INTO page_content_overrides (content_key, content_type, content_value)
SELECT 'hero.badge', 'TEXT', hero_badge_text FROM landing_content
WHERE id = 1 AND hero_badge_text IS NOT NULL AND hero_badge_text <> '';

INSERT INTO page_content_overrides (content_key, content_type, content_value)
SELECT 'principal', 'IMAGE', about_photo_base64 FROM landing_content
WHERE id = 1 AND about_photo_base64 IS NOT NULL AND about_photo_base64 <> '';

ALTER TABLE landing_content DROP COLUMN hero_badge_text;
ALTER TABLE landing_content DROP COLUMN about_photo_base64;
