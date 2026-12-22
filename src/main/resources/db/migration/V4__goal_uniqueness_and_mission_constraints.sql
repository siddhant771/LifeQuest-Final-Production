-- Preserve existing duplicate goals and their related records.
-- The earliest ID remains the canonical goal for uniqueness checks.
ALTER TABLE goals
    ADD COLUMN legacy_duplicate BOOLEAN NOT NULL DEFAULT FALSE;

WITH ranked AS (
    SELECT id, row_number() OVER (
        PARTITION BY owner_email, lower(btrim(title)), lower(btrim(category))
        ORDER BY id
    ) AS position
    FROM goals
)
UPDATE goals
SET legacy_duplicate = TRUE
FROM ranked
WHERE goals.id = ranked.id AND ranked.position > 1;

CREATE UNIQUE INDEX uq_goals_owner_title_category
    ON goals (owner_email, lower(btrim(title)), lower(btrim(category)))
    WHERE NOT legacy_duplicate;

ALTER TABLE roadmap_items
    ADD CONSTRAINT ck_roadmap_items_positive_xp CHECK (xp_reward > 0),
    ADD CONSTRAINT uq_roadmap_items_day UNIQUE (roadmap_id, day_number);
