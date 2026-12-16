
CREATE TABLE goals (
                       id BIGSERIAL PRIMARY KEY,
                       owner_email VARCHAR(255) NOT NULL,
                       title VARCHAR(150) NOT NULL,
                       category VARCHAR(50) NOT NULL,
                       target_description VARCHAR(500),
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE assessments (
                             id BIGSERIAL PRIMARY KEY,
                             goal_id BIGINT NOT NULL UNIQUE REFERENCES goals(id) ON DELETE CASCADE,
                             current_level VARCHAR(30) NOT NULL,
                             daily_minutes INTEGER NOT NULL,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roadmaps (
                          id BIGSERIAL PRIMARY KEY,
                          goal_id BIGINT NOT NULL UNIQUE REFERENCES goals(id) ON DELETE CASCADE,
                          title VARCHAR(150) NOT NULL,
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roadmap_items (
                               id BIGSERIAL PRIMARY KEY,
                               roadmap_id BIGINT NOT NULL REFERENCES roadmaps(id) ON DELETE CASCADE,
                               day_number INTEGER NOT NULL,
                               title VARCHAR(150) NOT NULL,
                               description VARCHAR(500) NOT NULL,
                               completed BOOLEAN NOT NULL DEFAULT FALSE
);
