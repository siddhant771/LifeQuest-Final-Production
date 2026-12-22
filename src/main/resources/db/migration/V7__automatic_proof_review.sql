ALTER TABLE mission_submissions
    ADD COLUMN proof_version INTEGER NOT NULL DEFAULT 1,
    ADD COLUMN auto_review_state VARCHAR(20) NOT NULL DEFAULT 'MANUAL';

UPDATE mission_submissions
SET auto_review_state = 'QUEUED'
WHERE status = 'PENDING_REVIEW' AND proof_file_name IS NOT NULL;

CREATE INDEX ix_mission_auto_review_queue
    ON mission_submissions (submitted_at)
    WHERE status = 'PENDING_REVIEW' AND auto_review_state = 'QUEUED';
