# Database and REST contract

One PostgreSQL database `shopgroz`, one schema per service. Each service migrates only its own:

```yaml
spring:
  flyway:
    schemas: auth_schema        # catalog_schema for the second service
    default-schema: auth_schema
  jpa:
    hibernate.ddl-auto: validate
    properties.hibernate.default_schema: auth_schema
```

## auth-user-service: `V1__create_auth_tables.sql`

```sql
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
```

## catalog-notification-service: `V1__create_catalog_tables.sql`

```sql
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
```

`seller_id`, `buyer_id`, `reviewer_id`, `target_user_id` reference `auth_schema.users` but deliberately have **no foreign key**, to keep services independent.

## REST: catalog → auth

```
GET http://auth-user-service:8081/internal/users/{userId}/contact
X-Internal-Api-Key: ${INTERNAL_API_KEY}
```

`200`:
```json
{ "userId": "uuid", "fullName": "Ivan Petrov", "email": "ivan@example.com",
  "phone": "+359888123456", "preferredChannel": "EMAIL", "reputationScore": 3 }
```
`phone` may be `null`. `401`: missing or wrong key. `404`: unknown user.

```
POST http://auth-user-service:8081/internal/users/contacts
X-Internal-Api-Key: ${INTERNAL_API_KEY}

{ "userIds": ["uuid", "uuid"] }
```
`200`: a list of the objects above; unknown ids are left out. Used for lists, so one request serves all users.

```
PUT http://auth-user-service:8081/internal/users/{userId}/reputation
X-Internal-Api-Key: ${INTERNAL_API_KEY}

{ "reputationScore": 3 }
```
`204`: stored. `401` and `404` as above.

- Base URL from `AUTH_SERVICE_URL`; timeout 2 seconds.
- `GET /api/notifications?page=0` returns at most 50 notifications, newest first (`page` starts at 0; the size is fixed). Per item: `id`, `listingId`, `listingTitle`, `buyerId`, `read`, `createdAt`, `contact: { "label", "link" }`, `contactAvailable`, `reputationScore`. `POST /api/listings/{id}/interest` returns 201 with no body; `PATCH /api/notifications/{id}/read` returns 204.
- **Never copy** contacts into the catalog database: fetch them when showing notifications (with the buyer's `reputationScore`).
- If auth does not respond: return the notification with `contact: null`, `contactAvailable: false`, `reputationScore: null`, and log the error.
- The listing list and details expose **only** `fullName` (seller name) and `reputationScore` from this response. Both return `{ "listing": {...}, "sellerName", "sellerReputationScore" }` per listing; the seller fields are `null` if auth does not respond.

## Reputation (MVP)

| Endpoint | Rules |
|---|---|
| `POST /api/listings/{id}/sold` `{ "buyerId" }` | Seller only (else 403). Buyer must have shown interest (else 400). Listing must be `ACTIVE` (else 409). Sets `buyer_id`, `status = 'SOLD'`. |
| `GET /api/deals` | Current user's `SOLD` listings as seller or buyer, with a `reviewed` flag. |
| `POST /api/reviews` `{ "listingId", "score", "comment" }` | Listing must be `SOLD` (else 409); only its seller or buyer (else 403). `score`: 1 or -1. `comment`: optional, max 500 chars. One per user per listing (else 409). |
| `GET /api/reviews?userId={id}` | Reviews received by that user. |

- `reviewer_id` = JWT `sub`; the server sets `target_user_id` to the other party. Never accept either from the client.
- `reputation_score` = `SUM(score)` of the reviews received; `reputation_reviews` is the source of truth.
- After the review is committed, send the new total to auth (`PUT`, idempotent). If auth fails: keep the review, return 201, log the error; the user's next received review fixes the score.
- `GET /api/listings` returns only `ACTIVE`; interest in a `SOLD` listing returns 409.

## Categories and images (optional per listing)

Built after CI/CD (`PLAN.md` 20a-20c). Tables already exist in `V1`; do not edit it.

`V2__seed_categories.sql` (catalog):

```sql
INSERT INTO catalog_schema.categories (name, slug) VALUES
    ('Electronics', 'electronics'),
    ('Clothing', 'clothing'),
    ('Books', 'books'),
    ('Home', 'home'),
    ('Sports', 'sports'),
    ('Other', 'other');
```

| Endpoint | Rules |
|---|---|
| `GET /api/categories` | All categories. |
| `POST /api/listings` | `categoryIds` is optional (none or many); unknown id 400. |
| `POST /api/listings/{id}/images` (multipart `file`) | Seller only (else 403). JPEG, PNG or WebP (else 400), max 5 MB (else 413), max 3 per listing (else 409). |
| `GET /api/images/{filename}` | Public, no JWT (`<img>` cannot send it). Unknown file 404. |

- Listing responses include `categories` and `imageUrls`; both may be empty.
- **Image bytes are never stored in the database.** Files go to file storage: the directory `IMAGES_DIR` on a persistent volume. `listing_images.image_url` holds only `/api/images/{uuid}.{ext}`.
- The server generates the file name and checks the type from the file content; never trust the client's name or `Content-Type`.

## Future extension (out of current scope)
- `revolut_tag` in `user_contacts` (new migration).
