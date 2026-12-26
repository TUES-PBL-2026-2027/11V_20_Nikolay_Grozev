CREATE TABLE auth_schema.users (
    id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    password_hash    text NOT NULL,
    full_name        text NOT NULL,
    is_verified      boolean NOT NULL DEFAULT false,
    reputation_score integer NOT NULL DEFAULT 0
);

CREATE TABLE auth_schema.user_contacts (
    id                uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id           uuid NOT NULL UNIQUE REFERENCES auth_schema.users(id) ON DELETE CASCADE,
    email             text NOT NULL UNIQUE,   -- stored lowercase; also used for login
    phone             text,
    preferred_channel text NOT NULL DEFAULT 'EMAIL' CHECK (preferred_channel IN ('EMAIL','PHONE')),
    CHECK (preferred_channel <> 'PHONE' OR phone IS NOT NULL)
);
