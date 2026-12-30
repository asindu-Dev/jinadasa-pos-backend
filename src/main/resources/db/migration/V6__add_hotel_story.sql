-- Shown on the welcome page.
ALTER TABLE settings
    ADD COLUMN opening_hours VARCHAR(100) NOT NULL DEFAULT '',
    ADD COLUMN founded_year  INT          NULL,
    ADD COLUMN image_version VARCHAR(36)  NULL;

-- The photo of the hotel. It has at most one row, with the id of the settings.
CREATE TABLE hotel_images (
    settings_id  BIGINT PRIMARY KEY,
    content_type VARCHAR(20) NOT NULL,
    data         MEDIUMBLOB  NOT NULL,
    CONSTRAINT fk_hotel_images_settings FOREIGN KEY (settings_id) REFERENCES settings (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
