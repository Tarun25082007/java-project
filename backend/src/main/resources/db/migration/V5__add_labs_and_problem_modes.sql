ALTER TABLE problems ADD COLUMN IF NOT EXISTS problem_type VARCHAR(32) NOT NULL DEFAULT 'STANDARD';
ALTER TABLE problems ADD COLUMN IF NOT EXISTS harness_code_json TEXT;

CREATE TABLE IF NOT EXISTS labs (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    course_code VARCHAR(64),
    description TEXT,
    access_code VARCHAR(64),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    allowed_languages VARCHAR(128) NOT NULL DEFAULT 'JAVA,C,PYTHON',
    hide_verdicts_until_end BOOLEAN NOT NULL DEFAULT FALSE,
    created_by BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS lab_problems (
    id BIGSERIAL PRIMARY KEY,
    lab_id BIGINT NOT NULL REFERENCES labs(id) ON DELETE CASCADE,
    problem_id BIGINT NOT NULL REFERENCES problems(id) ON DELETE CASCADE,
    order_index INTEGER NOT NULL DEFAULT 0,
    points INTEGER NOT NULL DEFAULT 100,
    UNIQUE (lab_id, problem_id)
);

CREATE TABLE IF NOT EXISTS lab_enrollments (
    id BIGSERIAL PRIMARY KEY,
    lab_id BIGINT NOT NULL REFERENCES labs(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (lab_id, user_id)
);

ALTER TABLE submissions ADD COLUMN IF NOT EXISTS lab_id BIGINT REFERENCES labs(id) ON DELETE SET NULL;
CREATE INDEX IF NOT EXISTS idx_submissions_lab_problem ON submissions(lab_id, problem_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_lab_problems_lab ON lab_problems(lab_id, order_index);
