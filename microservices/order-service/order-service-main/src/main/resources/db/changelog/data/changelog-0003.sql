-- liquibase formatted sql
-- changeset checkout:default-product-images
-- The store ships these images. Photos uploaded by an admin are kept.
UPDATE businesses
SET product_image_url = CASE product_id
    WHEN '5790e7f1-73ed-4187-81a3-9c30df5156d4' THEN '/checkout/images/products/iphone-17-pro-max.webp'
    WHEN 'd89fe29b-9094-48c6-a86b-10380fcfdfe7' THEN '/checkout/images/products/iphone-18-pro-max.webp'
    WHEN '05dcf47d-1612-4655-991a-805dbc98589a' THEN '/checkout/images/products/macbook-m5.webp'
    WHEN 'f8a2d153-9b79-4e45-95d7-1b3e3c8e7edb' THEN '/checkout/images/products/istad-sticker.svg'
END
WHERE product_image_url IS NULL
  AND product_id IN ('5790e7f1-73ed-4187-81a3-9c30df5156d4', 'd89fe29b-9094-48c6-a86b-10380fcfdfe7',
                     '05dcf47d-1612-4655-991a-805dbc98589a', 'f8a2d153-9b79-4e45-95d7-1b3e3c8e7edb');
