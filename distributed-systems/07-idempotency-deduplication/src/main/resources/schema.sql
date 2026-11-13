create table if not exists payments (
 payment_id varchar(36) primary key, from_account varchar(64) not null, to_account varchar(64) not null,
 amount numeric(19,2) not null check(amount > 0), currency varchar(3) not null,
 status varchar(24) not null, created_at timestamptz not null default now()
);
create table if not exists idempotency_keys (
 idempotency_key varchar(128) primary key, request_hash char(64) not null,
 response_body jsonb not null, http_status integer not null, created_at timestamptz not null default now()
);
create index if not exists idx_idempotency_created_at on idempotency_keys(created_at);
create table if not exists processed_events (
 event_id varchar(128) primary key, payment_id varchar(36) not null,
 event_type varchar(80) not null, processed_at timestamptz not null default now()
);
create table if not exists payment_event_audit (
 audit_id bigserial primary key, event_id varchar(128) not null unique,
 payment_id varchar(36) not null, event_type varchar(80) not null, created_at timestamptz not null default now()
);
