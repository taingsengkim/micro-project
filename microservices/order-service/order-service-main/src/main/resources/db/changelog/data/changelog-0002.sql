-- liquibase formatted sql
-- changeset checkout:small-test-product
INSERT INTO businesses (business_id, product_id, business_active, product_name, product_price)
VALUES ('7e465573-893f-45f9-848f-8679f98967a9', 'f8a2d153-9b79-4e45-95d7-1b3e3c8e7edb',
        true, 'ISTAD sticker', 0.50)
ON CONFLICT (business_id, product_id) DO NOTHING;
