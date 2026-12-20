ALTER TABLE solve_records
    ADD COLUMN IF NOT EXISTS updated_at timestamptz NOT NULL DEFAULT now();

ALTER TABLE algorithm_mastery
    ADD COLUMN IF NOT EXISTS updated_at timestamptz NOT NULL DEFAULT now();

CREATE TABLE IF NOT EXISTS solve_tombstones (
    user_id text NOT NULL REFERENCES user_profiles(clerk_user_id) ON DELETE CASCADE,
    client_id text NOT NULL,
    deleted_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, client_id)
);
