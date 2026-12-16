-- Accounts, credentials, shipments, idempotency, webhooks. Money is not involved; times are UTC.
CREATE TABLE accounts (
    id          text PRIMARY KEY,
    name        text NOT NULL,
    plan        text NOT NULL CHECK (plan IN ('free', 'pro')),
    created_at  timestamptz NOT NULL DEFAULT now()
);

-- API keys: only a SHA-256 hash is stored; the prefix (first 12 characters) finds the row.
CREATE TABLE api_keys (
    id          text PRIMARY KEY,
    account_id  text NOT NULL REFERENCES accounts(id),
    prefix      text NOT NULL UNIQUE,
    key_hash    text NOT NULL,
    created_at  timestamptz NOT NULL DEFAULT now(),
    revoked_at  timestamptz
);

-- OAuth2 clients (Spring Authorization Server's JDBC schema), one per account.
CREATE TABLE oauth2_registered_client (
    id                            varchar(100) PRIMARY KEY,
    client_id                     varchar(100) NOT NULL UNIQUE,
    client_id_issued_at           timestamp DEFAULT CURRENT_TIMESTAMP NOT NULL,
    client_secret                 varchar(200) DEFAULT NULL,
    client_secret_expires_at      timestamp DEFAULT NULL,
    client_name                   varchar(200) NOT NULL,
    client_authentication_methods varchar(1000) NOT NULL,
    authorization_grant_types     varchar(1000) NOT NULL,
    redirect_uris                 varchar(1000) DEFAULT NULL,
    post_logout_redirect_uris     varchar(1000) DEFAULT NULL,
    scopes                        varchar(1000) NOT NULL,
    client_settings               varchar(2000) NOT NULL,
    token_settings                varchar(2000) NOT NULL
);
CREATE TABLE account_clients (
    client_id   varchar(100) PRIMARY KEY REFERENCES oauth2_registered_client(client_id),
    account_id  text NOT NULL REFERENCES accounts(id)
);

CREATE TABLE shipments (
    id               text PRIMARY KEY,
    account_id       text NOT NULL REFERENCES accounts(id),
    reference        text NOT NULL,
    status           text NOT NULL CHECK (status IN ('created', 'picked_up', 'in_transit', 'out_for_delivery', 'delivered', 'cancelled')),
    origin           jsonb NOT NULL,
    destination      jsonb NOT NULL,
    weight_grams     integer NOT NULL CHECK (weight_grams > 0),
    weight_unit      text NOT NULL CHECK (weight_unit IN ('g', 'kg', 'lb')),
    tracking_number  text NOT NULL UNIQUE,
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now()
);
-- Listing: newest first per account, cursor on (created_at, id).
CREATE INDEX shipments_account_page ON shipments (account_id, created_at DESC, id DESC);
CREATE INDEX shipments_moving ON shipments (status, updated_at) WHERE status NOT IN ('delivered', 'cancelled');

-- First response per (account, key) is kept 24 hours; a retry gets it back unchanged.
CREATE TABLE idempotency_keys (
    account_id    text NOT NULL REFERENCES accounts(id),
    key           text NOT NULL,
    request_hash  text NOT NULL,
    status_code   integer,
    response      jsonb,
    created_at    timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (account_id, key)
);

CREATE TABLE webhook_endpoints (
    id          text PRIMARY KEY,
    account_id  text NOT NULL REFERENCES accounts(id),
    url         text NOT NULL,
    secret      text NOT NULL,
    events      text[] NOT NULL,
    active      boolean NOT NULL DEFAULT true,
    created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE events (
    id          text PRIMARY KEY,
    account_id  text NOT NULL REFERENCES accounts(id),
    type        text NOT NULL,
    data        jsonb NOT NULL,
    created_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX events_account_time ON events (account_id, created_at DESC);

-- One row per (event, endpoint); the dispatcher claims due rows with SKIP LOCKED.
CREATE TABLE webhook_deliveries (
    id               bigserial PRIMARY KEY,
    event_id         text NOT NULL REFERENCES events(id),
    endpoint_id      text NOT NULL REFERENCES webhook_endpoints(id),
    status           text NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'delivered', 'failed')),
    attempts         integer NOT NULL DEFAULT 0,
    next_attempt_at  timestamptz NOT NULL DEFAULT now(),
    last_status      integer,
    last_error       text,
    delivered_at     timestamptz
);
CREATE INDEX webhook_deliveries_due ON webhook_deliveries (next_attempt_at) WHERE status = 'pending';
CREATE INDEX webhook_deliveries_event ON webhook_deliveries (event_id);
