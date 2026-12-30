-- Optional photos of variants, such as Cola and Pepsi. They work like the item photos.
CREATE TABLE variant_images (
    variant_id   BIGINT PRIMARY KEY,
    content_type VARCHAR(20) NOT NULL,
    data         MEDIUMBLOB  NOT NULL,
    CONSTRAINT fk_variant_images_variant FOREIGN KEY (variant_id) REFERENCES item_variants (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

ALTER TABLE item_variants ADD COLUMN image_version VARCHAR(36) NULL;
