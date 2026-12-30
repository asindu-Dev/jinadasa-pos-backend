-- Menu prices are for a normal portion. A full portion costs more and uses more of the recipe.
ALTER TABLE settings
    ADD COLUMN full_portion_price DECIMAL(12, 2) NOT NULL DEFAULT 200.00,
    ADD COLUMN full_portion_recipe_percent DECIMAL(5, 2) NOT NULL DEFAULT 150.00;

ALTER TABLE items ADD COLUMN full_portion TINYINT(1) NOT NULL DEFAULT 0;

-- unit_price already includes the full portion price.
ALTER TABLE order_lines ADD COLUMN full_portion TINYINT(1) NOT NULL DEFAULT 0;
