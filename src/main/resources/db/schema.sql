DROP TABLE IF EXISTS notifications CASCADE;
DROP TABLE IF EXISTS ratings CASCADE;
DROP TABLE IF EXISTS tickets CASCADE;
DROP TABLE IF EXISTS distribution_requests CASCADE;
DROP TABLE IF EXISTS seat_categories CASCADE;
DROP TABLE IF EXISTS events CASCADE;
DROP TABLE IF EXISTS users CASCADE;

CREATE TABLE users (
    id            SERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'ORGANIZER', 'DISTRIBUTOR')),
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(20),
    email         VARCHAR(100),
    fee_percent   NUMERIC(5,2)
);

CREATE TABLE events (
    id                    SERIAL PRIMARY KEY,
    organizer_id          INTEGER      NOT NULL REFERENCES users(id),
    title                 VARCHAR(150) NOT NULL,
    event_type            VARCHAR(50)  NOT NULL,
    event_date            TIMESTAMP    NOT NULL,
    location              VARCHAR(150) NOT NULL,
    status                VARCHAR(20)  NOT NULL CHECK (status IN ('PLANNED', 'ON_SALE', 'FINISHED', 'CANCELLED')),
    max_tickets_per_buyer INTEGER      NOT NULL CHECK (max_tickets_per_buyer > 0)
);

CREATE TABLE seat_categories (
    id         SERIAL PRIMARY KEY,
    event_id   INTEGER       NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    name       VARCHAR(50)   NOT NULL,
    seat_count INTEGER       NOT NULL CHECK (seat_count > 0),
    price      NUMERIC(10,2) NOT NULL CHECK (price >= 0)
);

CREATE TABLE distribution_requests (
    id             SERIAL PRIMARY KEY,
    event_id       INTEGER     NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    distributor_id INTEGER     NOT NULL REFERENCES users(id),
    status         VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
    created_at     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (event_id, distributor_id)
);

CREATE TABLE tickets (
    id               SERIAL PRIMARY KEY,
    event_id         INTEGER       NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    seat_category_id INTEGER       NOT NULL REFERENCES seat_categories(id) ON DELETE CASCADE,
    seat_number      INTEGER       NOT NULL CHECK (seat_number > 0),
    distributor_id   INTEGER       NOT NULL REFERENCES users(id),
    buyer_name       VARCHAR(100)  NOT NULL,
    buyer_phone      VARCHAR(20)   NOT NULL,
    buyer_email      VARCHAR(100),
    price            NUMERIC(10,2) NOT NULL,
    sold_at          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (seat_category_id, seat_number)
);

CREATE TABLE ratings (
    id             SERIAL PRIMARY KEY,
    event_id       INTEGER      NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    distributor_id INTEGER      NOT NULL REFERENCES users(id),
    organizer_id   INTEGER      NOT NULL REFERENCES users(id),
    score          INTEGER      NOT NULL CHECK (score BETWEEN 1 AND 5),
    comment        VARCHAR(300),
    UNIQUE (event_id, distributor_id)
);

CREATE TABLE notifications (
    id         SERIAL PRIMARY KEY,
    user_id    INTEGER      NOT NULL REFERENCES users(id),
    message    VARCHAR(300) NOT NULL,
    type       VARCHAR(30)  NOT NULL CHECK (type IN ('NEW_REQUEST', 'SALES_REPORT', 'UPCOMING_UNSOLD')),
    is_read    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
