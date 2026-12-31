# ISTAD checkout microservices

The four Spring services run on Java 25. The companion FastAPI service and React website are in [payment-bakong-stripe](https://github.com/taingsengkim/payment-bakong-stripe).

## Local setup

Set JAVA_HOME to JDK 25. Copy .env.example to .env and set the database passwords, a local checkout password and a random ORDER_PAYMENT_SECRET shared with the payment service. The checkout account is named checkout. The IAM initializer creates it only on first startup. Set the OAuth provider credentials if you use those providers.

For fresh local infrastructure, create the ite-net Docker network and start the PostgreSQL and MongoDB Compose services from the project root. For existing services, use the corresponding passwords in .env.

```powershell
docker network create ite-net
docker compose --env-file .env -f deployment/postgres/docker-compose.yaml up -d
docker compose --env-file .env -f deployment/mongodb/docker-compose.yaml up -d
docker exec ite-postgres psql -U iteuser -d postgres -c "CREATE DATABASE db_checkout_iam OWNER iteuser"
./run-checkout.ps1
```

Create db_checkout_iam once. The checkout profile uses this database so it can coexist with older IAM schemas. The order database uses the existing Liquibase catalog. The services log to build/checkout. The login redirect is registered for http://127.0.0.1:8001/checkout/.

| Service | Port | Endpoints |
|---|---:|---|
| IAM | 39000 | /oauth2/authorize, /oauth2/token, /oauth2/jwks |
| Business | 9090 | GET /api/products and /api/products/{id} |
| Customer | 9091 | GET /api/customers/me |
| Order | 9092 | POST /api/orders and GET /api/orders/{id} |

Customer and Order validate the IAM JWT and payments scope. The order uses the authenticated customer's profile and current catalog prices. Only the payment service can call POST /internal/orders/{id}/paid with the shared secret, payment ID, currency and matching amount. Repeating the same confirmation is safe. A second payment ID cannot settle the same order.

The local website uses the existing businesses table as its product catalog. No product price is accepted from the website when placing an order.

The ISTAD sticker is a USD 0.50 catalog item for small payment tests.
