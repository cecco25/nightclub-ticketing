# Nightclub management

A web app for running a nightclub: customers buy event tickets online, and staff scan a QR code at the door.

Michael Cecchini and Francesco Pauselli built it for the Parallel and Distributed Systems course (2025/2026) at the University of Perugia. The user interface is in Italian.

## What it does

Customers can browse events, create an account, pay for a ticket through Stripe and find its QR code in their purchases.

Admins manage events, tickets, prices and users, check sales, and validate tickets with a phone or laptop camera.

The QR code holds a random code with no personal or purchase data. Each ticket works once: if two scanners read it at the same moment, a database lock lets only one of them through.

## Tech stack

| Part | Technology |
| --- | --- |
| Frontend | Astro, Vue, Tailwind CSS |
| Backend | Java 25, Spring Boot, JWT authentication |
| Database | PostgreSQL |
| Messaging | RabbitMQ |
| Payments | Stripe |
| Reverse proxy | Traefik |

The browser reaches the frontend and the REST API through Traefik over HTTPS. When a payment is confirmed, the backend publishes a message to RabbitMQ, and a consumer generates the QR code.

## Running it

You need Docker, Node.js (for the `npm` scripts) and a free [Stripe](https://dashboard.stripe.com/register) account in test mode.

1. Create your configuration file:

   ```sh
   cp backend/.env.example backend/.env
   ```

2. Fill in these values in `backend/.env`:

   - `JWT_SECRET`: the output of `openssl rand -base64 32`. The backend won't start without it.
   - `STRIPE_API_KEY`: your test secret key (`sk_test_...`) from the [Stripe dashboard](https://dashboard.stripe.com/test/apikeys).
   - `STRIPE_WEBHOOK_SECRET`: optional. Leave it empty to run locally: webhooks are then refused, and the payment is checked when the customer returns from Stripe.

3. Build and start everything:

   ```sh
   npm run docker:up
   ```

4. Open `https://localhost` and accept the browser warning about the self-signed certificate.

To stop it, run `npm run docker:down`.

## Trying it out

| Role | Username | Password |
| --- | --- | --- |
| Customer | `mariorossi` | `12345678` |
| Admin | `admin` | `12345678` |

To buy a ticket, use Stripe's test card `4242 4242 4242 4242` with any future expiry date and any CVC. No real money moves.

To scan it, log in as admin on a device with a camera and open the scanner page. A phone on the same network can reach the app at your computer's IP address.

The RabbitMQ dashboard is at `http://localhost:15672` (`guest` / `guest`), reachable only from the computer running Docker.

> [!WARNING]
> This is a demo, so don't deploy it as is. The accounts above are public, and the backend deletes and recreates all data every time it starts.

The QR code contains only a random code, which the backend looks up in the database. It isn't signed or encrypted because it holds no data to protect.

## Authors

| <a href="https://github.com/cecco25"><img src="https://github.com/cecco25.png" width="100" alt="cecco25"></a> | <a href="https://github.com/francescopausellii"><img src="https://github.com/francescopausellii.png" width="100" alt="francescopausellii"></a> |
| :---: | :---: |
| [Michael Cecchini](https://github.com/cecco25) | [Francesco Pauselli](https://github.com/francescopausellii) |
