-- =============================================================================
-- V6 — Per-school document layout: each school picks one of a fixed set of
-- printable-document styles (CLASSIC, MODERN, MINIMAL), applied consistently
-- across its report cards, ID cards, invoices, vouchers and financial reports.
-- =============================================================================
ALTER TABLE schools ADD COLUMN document_theme varchar(20) NOT NULL DEFAULT 'CLASSIC';
ALTER TABLE schools ADD CONSTRAINT schools_document_theme_check
    CHECK (document_theme IN ('CLASSIC', 'MODERN', 'MINIMAL'));

