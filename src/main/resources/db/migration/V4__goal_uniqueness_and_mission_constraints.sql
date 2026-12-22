-- Existing duplicate goals must be resolved before applying this index.
CREATE UNIQUE INDEX uq_goals_owner_title_category
    ON goals (owner_email, lower(btrim(title)), lower(btrim(category)));

ALTER TABLE roadmap_items
    ADD CONSTRAINT ck_roadmap_items_positive_xp CHECK (xp_reward > 0),
    ADD CONSTRAINT uq_roadmap_items_day UNIQUE (roadmap_id, day_number);
