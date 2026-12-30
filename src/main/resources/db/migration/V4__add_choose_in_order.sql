-- The menu shows such an item once, and the cashier chooses its variant on the order line.
ALTER TABLE items ADD COLUMN choose_in_order TINYINT(1) NOT NULL DEFAULT 0;
