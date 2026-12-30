-- Stored in the database, so the daily backup includes the photos.
CREATE TABLE item_images (
    item_id      BIGINT PRIMARY KEY,
    content_type VARCHAR(20) NOT NULL,
    data         MEDIUMBLOB  NOT NULL,
    CONSTRAINT fk_item_images_item FOREIGN KEY (item_id) REFERENCES items (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Changes with every new photo and is empty without one, so browsers know when to load it again.
ALTER TABLE items ADD COLUMN image_version VARCHAR(36) NULL;
