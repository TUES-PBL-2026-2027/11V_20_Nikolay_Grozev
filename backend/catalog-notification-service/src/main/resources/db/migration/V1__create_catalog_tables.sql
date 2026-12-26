CREATE TABLE catalog_schema.categories (
    id   uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name text NOT NULL UNIQUE,
    slug text NOT NULL UNIQUE
);

CREATE TABLE catalog_schema.listings (
    id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    seller_id        uuid NOT NULL,
    buyer_id         uuid,                    -- set when marked SOLD
    title            text NOT NULL,
    description      text NOT NULL,
    price            numeric(10,2) NOT NULL CHECK (price >= 0),
    meeting_location text,
    meeting_date     timestamptz,
    status           text NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','SOLD')),
    created_at       timestamptz NOT NULL DEFAULT now(),
    CHECK (status <> 'SOLD' OR buyer_id IS NOT NULL),
    CHECK (buyer_id <> seller_id)
);
CREATE INDEX idx_listings_status_created ON catalog_schema.listings (status, created_at DESC);

CREATE TABLE catalog_schema.listing_categories (
    listing_id  uuid NOT NULL REFERENCES catalog_schema.listings(id) ON DELETE CASCADE,
    category_id uuid NOT NULL REFERENCES catalog_schema.categories(id) ON DELETE CASCADE,
    PRIMARY KEY (listing_id, category_id)
);

CREATE TABLE catalog_schema.listing_images (
    id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id    uuid NOT NULL REFERENCES catalog_schema.listings(id) ON DELETE CASCADE,
    image_url     text NOT NULL,
    display_order integer NOT NULL DEFAULT 0
);

CREATE TABLE catalog_schema.notifications (
    id         uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id uuid NOT NULL REFERENCES catalog_schema.listings(id) ON DELETE CASCADE,
    seller_id  uuid NOT NULL,
    buyer_id   uuid NOT NULL,
    is_read    boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT now(),
    UNIQUE (listing_id, buyer_id),
    CHECK (seller_id <> buyer_id)
);
CREATE INDEX idx_notifications_seller ON catalog_schema.notifications (seller_id, created_at DESC);

CREATE TABLE catalog_schema.reputation_reviews (
    id             uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id     uuid NOT NULL REFERENCES catalog_schema.listings(id) ON DELETE CASCADE,
    reviewer_id    uuid NOT NULL,
    target_user_id uuid NOT NULL,
    score          integer NOT NULL CHECK (score IN (-1, 1)),
    comment        text,
    created_at     timestamptz NOT NULL DEFAULT now(),
    UNIQUE (listing_id, reviewer_id),
    CHECK (reviewer_id <> target_user_id)
);
CREATE INDEX idx_reviews_target ON catalog_schema.reputation_reviews (target_user_id);
