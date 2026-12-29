CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    active        TINYINT(1)   NOT NULL DEFAULT 1,
    token_version INT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_users_username UNIQUE (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE settings (
    id                     BIGINT PRIMARY KEY,
    hotel_name             VARCHAR(100)  NOT NULL,
    address                VARCHAR(255)  NOT NULL,
    phone                  VARCHAR(50)   NOT NULL,
    footer_message         VARCHAR(255)  NOT NULL,
    cashier_discount_limit DECIMAL(5, 2) NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO settings VALUES (1, 'Jinadasa Hotel', '', '', 'Thank you, come again!', 10.00);

CREATE TABLE bill_counter (
    id          BIGINT PRIMARY KEY,
    last_number BIGINT NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO bill_counter VALUES (1, 0);

CREATE TABLE categories (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(60) NOT NULL,
    active TINYINT(1)  NOT NULL DEFAULT 1,
    CONSTRAINT uk_categories_name UNIQUE (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE items (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    active      TINYINT(1)   NOT NULL DEFAULT 1,
    CONSTRAINT uk_items_name UNIQUE (name),
    CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE item_variants (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT         NOT NULL,
    name    VARCHAR(60)    NOT NULL,
    price   DECIMAL(12, 2) NOT NULL,
    active  TINYINT(1)     NOT NULL DEFAULT 1,
    CONSTRAINT uk_variants_item_name UNIQUE (item_id, name),
    CONSTRAINT fk_variants_item FOREIGN KEY (item_id) REFERENCES items (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE extras (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(60)    NOT NULL,
    price  DECIMAL(12, 2) NOT NULL,
    active TINYINT(1)     NOT NULL DEFAULT 1,
    CONSTRAINT uk_extras_name UNIQUE (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE item_extras (
    item_id  BIGINT NOT NULL,
    extra_id BIGINT NOT NULL,
    PRIMARY KEY (item_id, extra_id),
    CONSTRAINT fk_item_extras_item FOREIGN KEY (item_id) REFERENCES items (id),
    CONSTRAINT fk_item_extras_extra FOREIGN KEY (extra_id) REFERENCES extras (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Quantities are in g, ml or pieces. Average cost is per g, ml or piece.
CREATE TABLE ingredients (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)   NOT NULL,
    unit_type     VARCHAR(20)    NOT NULL,
    quantity      DECIMAL(14, 3) NOT NULL DEFAULT 0,
    average_cost  DECIMAL(16, 6) NOT NULL DEFAULT 0,
    warning_level DECIMAL(14, 3) NOT NULL DEFAULT 0,
    active        TINYINT(1)     NOT NULL DEFAULT 1,
    CONSTRAINT uk_ingredients_name UNIQUE (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE recipe_lines (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    variant_id    BIGINT         NULL,
    extra_id      BIGINT         NULL,
    ingredient_id BIGINT         NOT NULL,
    quantity      DECIMAL(14, 3) NOT NULL,
    CONSTRAINT uk_recipe_variant UNIQUE (variant_id, ingredient_id),
    CONSTRAINT uk_recipe_extra UNIQUE (extra_id, ingredient_id),
    CONSTRAINT ck_recipe_one_owner CHECK ((variant_id IS NULL) <> (extra_id IS NULL)),
    CONSTRAINT fk_recipe_variant FOREIGN KEY (variant_id) REFERENCES item_variants (id),
    CONSTRAINT fk_recipe_extra FOREIGN KEY (extra_id) REFERENCES extras (id),
    CONSTRAINT fk_recipe_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredients (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE purchases (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id BIGINT         NOT NULL,
    quantity      DECIMAL(14, 3) NOT NULL,
    total_price   DECIMAL(12, 2) NOT NULL,
    purchase_date DATE           NOT NULL,
    supplier      VARCHAR(100)   NULL,
    note          VARCHAR(255)   NULL,
    user_id       BIGINT         NOT NULL,
    created_at    DATETIME(3)    NOT NULL,
    INDEX ix_purchases_date (purchase_date),
    CONSTRAINT fk_purchases_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredients (id),
    CONSTRAINT fk_purchases_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE customers (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(100) NOT NULL,
    phone  VARCHAR(20)  NOT NULL,
    note   VARCHAR(255) NULL,
    active TINYINT(1)   NOT NULL DEFAULT 1,
    CONSTRAINT uk_customers_phone UNIQUE (phone)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE orders (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    bill_number          BIGINT         NOT NULL,
    request_key          VARCHAR(36)    NOT NULL,
    order_type           VARCHAR(20)    NOT NULL,
    status               VARCHAR(20)    NOT NULL,
    customer_id          BIGINT         NULL,
    subtotal             DECIMAL(12, 2) NOT NULL,
    discount_type        VARCHAR(20)    NULL,
    discount_value       DECIMAL(12, 2) NOT NULL DEFAULT 0,
    discount_amount      DECIMAL(12, 2) NOT NULL DEFAULT 0,
    discount_approved_by BIGINT         NULL,
    total                DECIMAL(12, 2) NOT NULL,
    cost                 DECIMAL(12, 2) NOT NULL,
    payment_method       VARCHAR(20)    NOT NULL,
    cash_received        DECIMAL(12, 2) NULL,
    change_amount        DECIMAL(12, 2) NULL,
    user_id              BIGINT         NOT NULL,
    completed_at         DATETIME(3)    NOT NULL,
    cancelled_at         DATETIME(3)    NULL,
    cancelled_by         BIGINT         NULL,
    cancel_reason        VARCHAR(255)   NULL,
    CONSTRAINT uk_orders_bill_number UNIQUE (bill_number),
    CONSTRAINT uk_orders_request_key UNIQUE (request_key),
    INDEX ix_orders_completed_status (completed_at, status),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_orders_approved_by FOREIGN KEY (discount_approved_by) REFERENCES users (id),
    CONSTRAINT fk_orders_cancelled_by FOREIGN KEY (cancelled_by) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Names, prices and costs are copies, so later changes never alter old orders.
CREATE TABLE order_lines (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id     BIGINT         NOT NULL,
    variant_id   BIGINT         NOT NULL,
    item_name    VARCHAR(100)   NOT NULL,
    variant_name VARCHAR(60)    NOT NULL,
    unit_price   DECIMAL(12, 2) NOT NULL,
    quantity     INT            NOT NULL,
    line_amount  DECIMAL(12, 2) NOT NULL,
    line_net     DECIMAL(12, 2) NOT NULL,
    line_cost    DECIMAL(12, 2) NOT NULL,
    had_recipe   TINYINT(1)     NOT NULL,
    CONSTRAINT fk_order_lines_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_order_lines_variant FOREIGN KEY (variant_id) REFERENCES item_variants (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE order_line_extras (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_line_id        BIGINT         NOT NULL,
    extra_id             BIGINT         NOT NULL,
    extra_name           VARCHAR(60)    NOT NULL,
    unit_price           DECIMAL(12, 2) NOT NULL,
    quantity_per_portion INT            NOT NULL,
    had_recipe           TINYINT(1)     NOT NULL,
    CONSTRAINT fk_line_extras_line FOREIGN KEY (order_line_id) REFERENCES order_lines (id),
    CONSTRAINT fk_line_extras_extra FOREIGN KEY (extra_id) REFERENCES extras (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE order_line_ingredients (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_line_id BIGINT         NOT NULL,
    ingredient_id BIGINT         NOT NULL,
    quantity      DECIMAL(14, 3) NOT NULL,
    unit_cost     DECIMAL(16, 6) NOT NULL,
    CONSTRAINT fk_line_ingredients_line FOREIGN KEY (order_line_id) REFERENCES order_lines (id),
    CONSTRAINT fk_line_ingredients_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredients (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE stock_movements (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id   BIGINT         NOT NULL,
    quantity_change DECIMAL(14, 3) NOT NULL,
    unit_cost       DECIMAL(16, 6) NOT NULL,
    type            VARCHAR(20)    NOT NULL,
    reason          VARCHAR(255)   NULL,
    order_id        BIGINT         NULL,
    purchase_id     BIGINT         NULL,
    user_id         BIGINT         NOT NULL,
    created_at      DATETIME(3)    NOT NULL,
    INDEX ix_movements_ingredient_time (ingredient_id, created_at),
    INDEX ix_movements_type_time (type, created_at),
    CONSTRAINT fk_movements_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredients (id),
    CONSTRAINT fk_movements_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_movements_purchase FOREIGN KEY (purchase_id) REFERENCES purchases (id),
    CONSTRAINT fk_movements_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE cost_corrections (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id BIGINT         NOT NULL,
    old_cost      DECIMAL(16, 6) NOT NULL,
    new_cost      DECIMAL(16, 6) NOT NULL,
    reason        VARCHAR(255)   NOT NULL,
    user_id       BIGINT         NOT NULL,
    created_at    DATETIME(3)    NOT NULL,
    CONSTRAINT fk_corrections_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredients (id),
    CONSTRAINT fk_corrections_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
