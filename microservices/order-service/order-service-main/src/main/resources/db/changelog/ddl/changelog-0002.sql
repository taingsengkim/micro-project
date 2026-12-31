-- liquibase formatted sql
-- changeset checkout:order-payment
ALTER TABLE orders ADD COLUMN IF NOT EXISTS payment_id varchar(64) UNIQUE;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS checkout_username varchar(255);
