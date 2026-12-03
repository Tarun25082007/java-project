ALTER TABLE users ADD COLUMN IF NOT EXISTS token_version BIGINT NOT NULL DEFAULT 0;

CREATE INDEX IF NOT EXISTS idx_submissions_created_id ON submissions(created_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS idx_submissions_verdict_created ON submissions(verdict, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_submissions_language_created ON submissions(language, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_submissions_problem_id_desc ON submissions(problem_id, id DESC);
CREATE INDEX IF NOT EXISTS idx_lab_enrollments_user ON lab_enrollments(user_id);
