CREATE TABLE
    IF NOT EXISTS users (
        id BIGSERIAL PRIMARY KEY,
        name VARCHAR(255) NOT NULL,
        surname VARCHAR(255) NOT NULL,
        username VARCHAR(255) NOT NULL UNIQUE,
        email VARCHAR(255) NOT NULL UNIQUE,
        password VARCHAR(255) NOT NULL,
        role VARCHAR(50) NOT NULL DEFAULT 'USER',
        created_at TIMESTAMP NOT NULL,
        updated_at TIMESTAMP NOT NULL
    );

CREATE TABLE
    IF NOT EXISTS ticket_types (
        id BIGSERIAL PRIMARY KEY,
        name VARCHAR(255) NOT NULL,
        created_at TIMESTAMP NOT NULL,
        updated_at TIMESTAMP NOT NULL
    );

CREATE TABLE
    IF NOT EXISTS events (
        id BIGSERIAL PRIMARY KEY,
        name VARCHAR(255) NOT NULL,
        date TIMESTAMP NOT NULL,
        description TEXT,
        image_url VARCHAR(500),
        publication_date TIMESTAMP,
        created_at TIMESTAMP NOT NULL,
        updated_at TIMESTAMP NOT NULL
    );

CREATE TABLE
    IF NOT EXISTS tickets (
        id BIGSERIAL PRIMARY KEY,
        price NUMERIC(19, 2) NOT NULL,
        available_quantity INTEGER NOT NULL,
        start_sale_date TIMESTAMP,
        end_sale_date TIMESTAMP NOT NULL,
        event_id BIGINT REFERENCES events (id),
        ticket_type_id BIGINT REFERENCES ticket_types (id),
        created_at TIMESTAMP NOT NULL,
        updated_at TIMESTAMP NOT NULL
    );

CREATE TABLE
    IF NOT EXISTS purchases (
        id BIGSERIAL PRIMARY KEY,
        status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
        payment_date TIMESTAMP,
        total_amount NUMERIC(19, 2) NOT NULL,
        quantity INTEGER NOT NULL,
        currency VARCHAR(10) NOT NULL,
        verified BOOLEAN NOT NULL DEFAULT FALSE,
        stripe_session_id VARCHAR(255) UNIQUE,
        stripe_payment_intent_id VARCHAR(255) UNIQUE,
        qr_code TEXT,
        ticket_code VARCHAR(36) UNIQUE,
        validated_at TIMESTAMP,
        user_id BIGINT REFERENCES users (id),
        ticket_id BIGINT REFERENCES tickets (id),
        created_at TIMESTAMP NOT NULL,
        updated_at TIMESTAMP NOT NULL
    );

ALTER TABLE purchases
ADD COLUMN IF NOT EXISTS ticket_code VARCHAR(36) UNIQUE;