-- liquibase formatted sql
-- changeset checkout:product-image-url
ALTER TABLE businesses ADD COLUMN IF NOT EXISTS product_image_url varchar(500);
