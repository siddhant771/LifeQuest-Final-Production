
CREATE TABLE mission_submissions (
                                     id BIGSERIAL PRIMARY KEY,
                                     roadmap_item_id BIGINT NOT NULL UNIQUE
                                         REFERENCES roadmap_items(id) ON DELETE CASCADE,
                                     owner_email VARCHAR(255) NOT NULL,
                                     proof_text VARCHAR(1000) NOT NULL,
                                     proof_url VARCHAR(500),
                                     status VARCHAR(30) NOT NULL DEFAULT 'PENDING_REVIEW',
                                     reviewer_note VARCHAR(500),
                                     submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     reviewed_at TIMESTAMP
);

CREATE TABLE user_progress (
                               id BIGSERIAL PRIMARY KEY,
                               owner_email VARCHAR(255) NOT NULL UNIQUE,
                               total_xp INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE xp_transactions (
                                 id BIGSERIAL PRIMARY KEY,
                                 owner_email VARCHAR(255) NOT NULL,
                                 submission_id BIGINT NOT NULL UNIQUE
                                     REFERENCES mission_submissions(id),
                                 xp_amount INTEGER NOT NULL,
                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE roadmap_items
    ADD COLUMN IF NOT EXISTS xp_reward INTEGER NOT NULL DEFAULT 50;
