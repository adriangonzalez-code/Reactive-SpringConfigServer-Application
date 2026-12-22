CREATE TABLE IF NOT EXISTS scopes (
    id uuid PRIMARY KEY,
    name text,
    description text,
    access_secret_key uuid,
    created_at timestamp,
    updated_at timestamp,
    version bigint
);

CREATE CUSTOM INDEX IF NOT EXISTS scopes_name_idx ON scopes (name)
    USING 'StorageAttachedIndex';
