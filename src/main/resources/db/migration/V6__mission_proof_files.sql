ALTER TABLE mission_submissions
    ADD COLUMN proof_file_name VARCHAR(255),
    ADD COLUMN proof_file_type VARCHAR(100);

CREATE TABLE mission_proof_files (
    submission_id BIGINT PRIMARY KEY REFERENCES mission_submissions(id) ON DELETE CASCADE,
    file_content BYTEA NOT NULL
);
