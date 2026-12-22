-- Retain legacy assessment columns for existing installations.
ALTER TABLE assessments
    ALTER COLUMN current_level DROP NOT NULL,
    ALTER COLUMN daily_minutes DROP NOT NULL,
    ADD COLUMN goal_outcome VARCHAR(500),
    ADD COLUMN available_days INTEGER;

UPDATE assessments a
SET goal_outcome = COALESCE(NULLIF(btrim(g.target_description), ''), g.title),
    available_days = GREATEST(1, LEAST(365, COALESCE(NULLIF((
        SELECT count(*) FROM roadmap_items i
        JOIN roadmaps r ON r.id = i.roadmap_id
        WHERE r.goal_id = a.goal_id
    ), 0), 5)))::integer
FROM goals g
WHERE g.id = a.goal_id;

ALTER TABLE assessments
    ALTER COLUMN goal_outcome SET NOT NULL,
    ALTER COLUMN available_days SET NOT NULL,
    ADD CONSTRAINT ck_assessment_available_days CHECK (available_days BETWEEN 1 AND 365);
