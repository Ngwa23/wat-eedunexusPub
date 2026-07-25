-- =============================================================================
-- V26 — Standardize fee terminology on installments across every school.
--
-- Fee schedules/invoices used generic "Term 1/2/3" labels by default (see V14),
-- while schools that bill in fixed calendar installments (see V24) used
-- "1st/2nd/3rd Installment" as the term but still duplicated it verbatim into
-- the label/description. This migration:
--   1. Converts every remaining "Term 1/2/3" schedule line and invoice row
--      (any school) to the "1st/2nd/3rd Installment" term.
--   2. Normalizes the label/description for every installment line/invoice
--      (old or newly converted) to "Installment 1/2/3", distinct from the
--      term itself. Registration is untouched.
-- Going forward, FeeSchedule.java (the template for schools created after
-- this migration) already uses this same convention.
-- =============================================================================

-- fee_schedule_lines: Term 1/2/3 -> 1st/2nd/3rd Installment (term + label)
UPDATE fee_schedule_lines SET term = '1st Installment', label = 'Installment 1' WHERE term = 'Term 1';
UPDATE fee_schedule_lines SET term = '2nd Installment', label = 'Installment 2' WHERE term = 'Term 2';
UPDATE fee_schedule_lines SET term = '3rd Installment', label = 'Installment 3' WHERE term = 'Term 3';

-- fee_schedule_lines: lines already using the installment term (e.g. FAITH) get the label normalized too
UPDATE fee_schedule_lines SET label = 'Installment 1' WHERE term = '1st Installment' AND label <> 'Installment 1';
UPDATE fee_schedule_lines SET label = 'Installment 2' WHERE term = '2nd Installment' AND label <> 'Installment 2';
UPDATE fee_schedule_lines SET label = 'Installment 3' WHERE term = '3rd Installment' AND label <> 'Installment 3';

-- fee_invoices: same conversion, term + description
UPDATE fee_invoices SET term = '1st Installment', description = 'Installment 1' WHERE term = 'Term 1';
UPDATE fee_invoices SET term = '2nd Installment', description = 'Installment 2' WHERE term = 'Term 2';
UPDATE fee_invoices SET term = '3rd Installment', description = 'Installment 3' WHERE term = 'Term 3';

UPDATE fee_invoices SET description = 'Installment 1' WHERE term = '1st Installment' AND description <> 'Installment 1';
UPDATE fee_invoices SET description = 'Installment 2' WHERE term = '2nd Installment' AND description <> 'Installment 2';
UPDATE fee_invoices SET description = 'Installment 3' WHERE term = '3rd Installment' AND description <> 'Installment 3';
