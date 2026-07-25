-- Per-school document brand colors (report cards, ID cards, invoices, vouchers, financial
-- reports). Defaults match the app's original navy/gold look, so existing schools are
-- unaffected until they pick their own.
ALTER TABLE schools ADD COLUMN primary_color VARCHAR(7) NOT NULL DEFAULT '#1e3a8a';
ALTER TABLE schools ADD COLUMN secondary_color VARCHAR(7) NOT NULL DEFAULT '#d4a537';
