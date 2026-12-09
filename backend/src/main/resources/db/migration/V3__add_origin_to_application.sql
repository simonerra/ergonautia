ALTER TABLE application
    ADD COLUMN origin_type TEXT NOT NULL,
    ADD COLUMN origin_id   UUID NOT NULL,
    ADD CONSTRAINT application_origin_unique UNIQUE (origin_type, origin_id);
