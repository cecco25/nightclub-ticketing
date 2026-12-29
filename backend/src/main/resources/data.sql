TRUNCATE TABLE purchases,
tickets,
events,
ticket_types,
users RESTART IDENTITY CASCADE;

INSERT INTO
    users (
        id,
        name,
        surname,
        username,
        email,
        password,
        role,
        created_at,
        updated_at
    )
VALUES
    (
        1,
        'Mario',
        'Rossi',
        'mariorossi',
        'mario.rossi@nightclub.com',
        '$2a$12$ncd1MHJc7uHI2dni05Udpe.Cwgy6puQdAwX9tcS8A3zuiWZyM2dkO',
        'USER',
        NOW (),
        NOW ()
    ),
    (
        2,
        'Giulia',
        'Bianchi',
        'giuliabianchi',
        'giulia.bianchi@nightclub.com',
        '$2a$12$ncd1MHJc7uHI2dni05Udpe.Cwgy6puQdAwX9tcS8A3zuiWZyM2dkO',
        'USER',
        NOW (),
        NOW ()
    ),
    (
        3,
        'Admin',
        'Nightclub',
        'admin',
        'admin@nightclub.com',
        '$2a$12$ncd1MHJc7uHI2dni05Udpe.Cwgy6puQdAwX9tcS8A3zuiWZyM2dkO',
        'ADMIN',
        NOW (),
        NOW ()
    );

INSERT INTO
    ticket_types (id, name, created_at, updated_at)
VALUES
    (1, 'Standard', NOW (), NOW ()),
    (2, 'VIP', NOW (), NOW ()),
    (3, 'Backstage', NOW (), NOW ());

INSERT INTO
    events (
        id,
        name,
        date,
        description,
        image_url,
        publication_date,
        created_at,
        updated_at
    )
VALUES
    (
        1,
        'Opening Season Party',
        NOW () + INTERVAL '10 days',
        'Grand opening with house and techno guests.',
        'https://images.example.com/events/opening-season-party.jpg',
        NOW (),
        NOW (),
        NOW ()
    ),
    (
        2,
        'Summer Neon Night',
        NOW () + INTERVAL '25 days',
        'Neon themed dance night with live DJ sets.',
        'https://images.example.com/events/summer-neon-night.jpg',
        NOW (),
        NOW (),
        NOW ()
    );

INSERT INTO
    tickets (
        id,
        price,
        available_quantity,
        start_sale_date,
        end_sale_date,
        event_id,
        ticket_type_id,
        created_at,
        updated_at
    )
VALUES
    (
        1,
        25.00,
        300,
        NOW (),
        NOW () + INTERVAL '9 days',
        1,
        1,
        NOW (),
        NOW ()
    ),
    (
        2,
        60.00,
        80,
        NOW (),
        NOW () + INTERVAL '9 days',
        1,
        2,
        NOW (),
        NOW ()
    ),
    (
        3,
        30.00,
        250,
        NOW (),
        NOW () + INTERVAL '24 days',
        2,
        1,
        NOW (),
        NOW ()
    ),
    (
        4,
        90.00,
        40,
        NOW (),
        NOW () + INTERVAL '24 days',
        2,
        3,
        NOW (),
        NOW ()
    );

/* INSERT INTO
purchases (
id,
status,
payment_date,
total_amount,
quantity,
currency,
verified,
stripe_session_id,
stripe_payment_intent_id,
user_id,
ticket_id,
created_at,
updated_at
)
VALUES
(
1,
'COMPLETED',
NOW () - INTERVAL '1 day',
25.00,
1,
'EUR',
TRUE,
'sess_12345',
'pi_12345',
1,
1,
NOW () - INTERVAL '1 day',
NOW () - INTERVAL '1 day'
),
(
2,
'PENDING',
NULL,
60.00,
1,
'EUR',
FALSE,
'sess_67890',
'pi_67890',
2,
2,
NOW (),
NOW ()
),
(
3,
'COMPLETED',
NOW () - INTERVAL '2 days',
90.00,
1,
'EUR',
TRUE,
'sess_54321',
'pi_54321',
1,
4,
NOW () - INTERVAL '2 days',
NOW () - INTERVAL '2 days'
); */
SELECT
    setval (
        'users_id_seq',
        (
            SELECT
                MAX(id)
            FROM
                users
        )
    );

SELECT
    setval (
        'ticket_types_id_seq',
        (
            SELECT
                MAX(id)
            FROM
                ticket_types
        )
    );

SELECT
    setval (
        'events_id_seq',
        (
            SELECT
                MAX(id)
            FROM
                events
        )
    );

SELECT
    setval (
        'tickets_id_seq',
        (
            SELECT
                MAX(id)
            FROM
                tickets
        )
    );

/* SELECT
setval (
'purchases_id_seq',
(
SELECT
MAX(id)
FROM
purchases
)
); */