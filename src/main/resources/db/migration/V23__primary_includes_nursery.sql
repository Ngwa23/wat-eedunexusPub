-- =============================================================================
-- V23 — A PRIMARY school now includes its nursery section (Pre-Nursery, Nursery
-- 1, Nursery 2) as part of the same institution, matching how a Cameroonian
-- "primary school" is typically run — one institution spanning Pre-Nursery
-- through Class 6, not separate schools (see SchoolCurriculumService). This
-- only changes what a *newly created* PRIMARY school is seeded with; this
-- migration backfills the same classes + early-years subjects onto every
-- PRIMARY school that already exists, skipping anything that already has a
-- class/subject of that exact name (so re-running this logic, or a school
-- that already added its own "Nursery 1", never creates a duplicate).
-- =============================================================================

-- Nursery/Pre-Nursery classes for every existing active PRIMARY school.
INSERT INTO school_classes (school_id, name, grade_level, capacity, deleted)
SELECT s.id, v.name, v.name, 30, false
FROM schools s
CROSS JOIN (VALUES ('Pre-Nursery'), ('Nursery 1'), ('Nursery 2')) AS v(name)
WHERE s.school_level = 'PRIMARY' AND s.deleted = false
  AND NOT EXISTS (
      SELECT 1 FROM school_classes c
      WHERE c.school_id = s.id AND c.name = v.name AND c.deleted = false
  );

-- Early-years subjects for every existing active PRIMARY school.
INSERT INTO subjects (school_id, name, code, coefficient, deleted)
SELECT s.id, v.name, v.code, v.coefficient, false
FROM schools s
CROSS JOIN (VALUES
    ('Numeracy', 'NUM', 2),
    ('Literacy (English)', 'LITE', 2),
    ('Literacy (French)', 'LITF', 2),
    ('Creative Arts', 'CART', 1),
    ('Physical Development', 'PD', 1),
    ('Health & Hygiene', 'HH', 1)
) AS v(name, code, coefficient)
WHERE s.school_level = 'PRIMARY' AND s.deleted = false
  AND NOT EXISTS (
      SELECT 1 FROM subjects sub
      WHERE sub.school_id = s.id AND sub.name = v.name AND sub.deleted = false
  );
