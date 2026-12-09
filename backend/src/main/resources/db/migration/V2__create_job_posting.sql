CREATE TABLE job_posting (
    id          UUID PRIMARY KEY,
    company     TEXT NOT NULL,
    role        TEXT NOT NULL,
    url         TEXT,
    description TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
