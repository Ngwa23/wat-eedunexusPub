-- =============================================================================
-- V5 — Per-school branding: a logo image for documents (invoices, ID cards,
-- report cards, etc.) that reference a specific school.
-- =============================================================================
ALTER TABLE schools ADD COLUMN logo_base64 text;
