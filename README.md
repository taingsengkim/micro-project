# ISTAD e-commerce microservices

Spring Boot services for sign-in, products, customers and orders. The payment service and the website are in [payment-bakong-stripe](https://github.com/taingsengkim/payment-bakong-stripe).

## Services used by the store

| Service | Port | Main endpoints |
|---|---:|---|
| IAM | 9000 | /oauth2/authorize, /oauth2/token, /oauth2/jwks |
| Business (products) | 9090 | GET /api/products, GET /api/products/{id}, POST /api/products, PUT /api/products/{id}, DELETE /api/products/{id} |
| Customer | 9091 | GET /api/customers/me |
| Order | 9092 | POST /api/orders, GET /api/orders/{id}, POST /internal/orders/{id}/paid |

The project also has gateway, email and notification services, and Kafka, Consul and CDC deployments under `deployment/`.

## Setup

You need JDK 25 and Docker Desktop. Run these commands from the project root in PowerShell.

```powershell
docker network create ite-net
docker compose -f deployment/postgres/docker-compose.yaml up -d
docker compose -f deployment/mongodb/docker-compose.yaml up -d
docker compose -f deployment/consul/docker-compose.yaml up -d
if (!(Test-Path .env)) { Copy-Item .env.example .env }
```

PostgreSQL creates its databases on first start. Fill in `.env`:

- `ITE_DB_PASSWORD` is the PostgreSQL password from `deployment/postgres/docker-compose.yaml`.
- `ORDER_PAYMENT_SECRET` is a long random value. Use the same one in the payment service.
- The social sign-in values belong to IAM, which reads them as environment variables. Add them to its run configuration.

Open the project in IntelliJ IDEA, reload Gradle and run these applications with the project root as the working directory: IAM, `BusinessApplicationService`, `CustomerApplicationService` and `OrderApplicationService`. Order Service creates and updates the product and order tables with Liquibase, so start it before opening the store.

Check that products load:

```powershell
Invoke-RestMethod http://localhost:9090/api/products
```

## How the store uses the services

- The website signs in with the `checkout-web` OAuth client and PKCE. IAM registers this client when it starts.
- Anyone can read products. Creating, updating or removing a product needs an access token with the `ADMIN` role. Removing a product hides it and keeps earlier orders.
- Customer and Order validate the token and require the `payments` scope.
- Order Service reads prices from the product table. It never accepts a price from the website.
- After a verified payment, the payment service calls `POST /internal/orders/{id}/paid` with the `X-Payment-Secret` header. Repeating the same confirmation is safe, and a second payment cannot settle the same order.

```http
POST http://localhost:9090/api/products
Authorization: Bearer <access token>
Content-Type: application/json

{"name":"AirPods Pro","price":249.00}
```

The ISTAD sticker costs USD 0.50 and is useful for small payment tests.
