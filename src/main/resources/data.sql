DELETE FROM products;

INSERT INTO products (code, name, price_eur, is_available)
VALUES
    ('PRD-1001', 'Wireless Keyboard', 39.99, true),
    ('PRD-1002', 'Gaming Mouse', 29.99, true),
    ('PRD-1003', 'Mechanical Keyboard', 89.50, false),
    ('PRD-1004', 'USB-C Cable', 9.99, true),
    ('PRD-1005', 'Laptop Stand', 24.45, true),
    ('PRD-1006', 'Webcam HD', 49.99, true),
    ('PRD-1007', 'Wireless Headphones', 79.99, true),
    ('PRD-1008', 'Portable SSD 1TB', 129.99, true),
    ('PRD-1009', 'Bluetooth Speaker', 39.50, false),
    ('PRD-1010', 'Ergonomic Chair', 199.99, true),
    ('PRD-1011', 'Monitor 27 inch', 229.99, true),
    ('PRD-1012', 'Laptop Sleeve', 19.99, true),
    ('PRD-1013', 'USB Hub', 14.95, true),
    ('PRD-1014', 'Wireless Charger', 24.99, false),
    ('PRD-1015', 'Desk Lamp LED', 34.49, true);
