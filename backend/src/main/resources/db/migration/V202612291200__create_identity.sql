CREATE TABLE users (
    id           uuid PRIMARY KEY,
    display_name text CHECK (char_length(display_name) <= 100),
    status       text        NOT NULL CHECK (status IN ('ACTIVE', 'BLOCKED')),
    created_at   timestamptz NOT NULL,
    updated_at   timestamptz NOT NULL
);

CREATE TABLE user_roles (
    user_id uuid NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role    text NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    PRIMARY KEY (user_id, role)
);

CREATE TABLE external_identities (
    id             uuid PRIMARY KEY,
    user_id        uuid        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    provider       text        NOT NULL CHECK (provider IN ('GOOGLE')),
    subject        text        NOT NULL CHECK (char_length(subject) <= 255),
    email          text        NOT NULL CHECK (char_length(email) <= 320),
    email_verified boolean     NOT NULL,
    created_at     timestamptz NOT NULL,
    UNIQUE (provider, subject)
);
CREATE INDEX idx_external_identities_user_id ON external_identities (user_id);

-- Only SHA-256 hashes are stored: a database leak does not expose usable sessions.
CREATE TABLE refresh_tokens (
    id          uuid PRIMARY KEY,
    user_id     uuid        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    family_id   uuid        NOT NULL,
    token_hash  text        NOT NULL UNIQUE CHECK (char_length(token_hash) = 64),
    replaced_by uuid REFERENCES refresh_tokens (id) ON DELETE SET NULL,
    expires_at  timestamptz NOT NULL,
    revoked_at  timestamptz,
    created_at  timestamptz NOT NULL
);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_family_id ON refresh_tokens (family_id);
CREATE INDEX idx_refresh_tokens_replaced_by ON refresh_tokens (replaced_by);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens (expires_at);

CREATE TABLE login_nonces (
    nonce_hash text PRIMARY KEY CHECK (char_length(nonce_hash) = 64),
    expires_at timestamptz NOT NULL,
    used_at    timestamptz
);
CREATE INDEX idx_login_nonces_expires_at ON login_nonces (expires_at);
