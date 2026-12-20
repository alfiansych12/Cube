CREATE TABLE IF NOT EXISTS user_profiles (
    clerk_user_id text PRIMARY KEY,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS solve_records (
    user_id text NOT NULL REFERENCES user_profiles(clerk_user_id) ON DELETE CASCADE,
    client_id text NOT NULL,
    cube_type text NOT NULL CHECK (cube_type IN ('2x2', '3x3', '4x4', '5x5')),
    time_millis bigint NOT NULL CHECK (time_millis >= 0),
    scramble text NOT NULL,
    solved_at timestamptz NOT NULL,
    penalty text NOT NULL CHECK (penalty IN ('OK', '+2', 'DNF')),
    PRIMARY KEY (user_id, client_id)
);

CREATE INDEX IF NOT EXISTS solve_records_user_solved_at_idx
    ON solve_records (user_id, solved_at DESC);

CREATE TABLE IF NOT EXISTS algorithm_mastery (
    user_id text NOT NULL REFERENCES user_profiles(clerk_user_id) ON DELETE CASCADE,
    algorithm_id text NOT NULL,
    method_id text NOT NULL,
    is_mastered boolean NOT NULL DEFAULT false,
    is_bookmarked boolean NOT NULL DEFAULT false,
    practice_count integer NOT NULL DEFAULT 0 CHECK (practice_count >= 0),
    last_practiced_at timestamptz NOT NULL,
    PRIMARY KEY (user_id, algorithm_id)
);
