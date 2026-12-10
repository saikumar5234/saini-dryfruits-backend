-- Run after taking a full backup of sainidryfruitsdb.
-- Keep product.category for backward compatibility.

CREATE TABLE IF NOT EXISTS product_categories (
    product_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (product_id, category_id),
    CONSTRAINT fk_product_categories_product
        FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE CASCADE,
    CONSTRAINT fk_product_categories_category
        FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
);

-- Copy existing single-category assignments. INSERT IGNORE makes reruns safe.
INSERT IGNORE INTO product_categories (product_id, category_id)
SELECT p.id, c.id
FROM product p
JOIN categories c ON LOWER(TRIM(c.name)) = LOWER(TRIM(p.category));

-- Review products that did not match an existing category before deploying.
SELECT p.id, p.category
FROM product p
LEFT JOIN product_categories pc ON pc.product_id = p.id
WHERE pc.product_id IS NULL;
