-- Every school so far shares the same default navy/gold (that was the column default before
-- this feature existed). Backfill each with a distinct pair from the same 12-color palette
-- SchoolController auto-assigns to new schools, ordered by id so it's deterministic and never
-- collides for the first 12 schools. A SUPERADMIN can still override any school's colors
-- afterwards from the dashboard.
WITH ranked AS (
    SELECT id, ROW_NUMBER() OVER (ORDER BY id) - 1 AS rn FROM schools
)
UPDATE schools s SET
    primary_color = (ARRAY['#1e3a8a','#7c2d12','#166534','#6d28d9','#9f1239','#0f766e',
                            '#4338ca','#1e40af','#065f46','#86198f','#78350f','#164e63'])[(r.rn % 12) + 1],
    secondary_color = (ARRAY['#d4a537','#f2d98a','#fbbf24','#fde68a','#fcd34d','#fed7aa',
                              '#fca5a5','#fdba74','#fde047','#fbcfe8','#fed7aa','#a5f3fc'])[(r.rn % 12) + 1]
FROM ranked r
WHERE s.id = r.id;
