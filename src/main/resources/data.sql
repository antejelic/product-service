DELETE FROM products;

INSERT INTO products (code, name, price_eur, is_available)
VALUES
    ('PRD-100001', 'Wireless Keyboard', 39.99, true),
    ('PRD-100002', 'Gaming Mouse', 29.99, true),
    ('PRD-100003', 'Mechanical Keyboard', 89.50, false),
    ('PRD-100004', 'USB-C Cable', 9.99, true),
    ('PRD-100005', 'Laptop Stand', 24.45, true),
    ('PRD-100006', 'Webcam HD', 49.99, true),
    ('PRD-100007', 'Wireless Headphones', 79.99, true),
    ('PRD-100008', 'Portable SSD 1TB', 129.99, true),
    ('PRD-100009', 'Bluetooth Speaker', 39.50, false),
    ('PRD-100010', 'Ergonomic Chair', 199.99, true),
    ('PRD-100011', 'Monitor 27 inch', 229.99, true),
    ('PRD-100012', 'Laptop Sleeve', 19.99, true),
    ('PRD-100013', 'USB Hub', 14.95, true),
    ('PRD-100014', 'Wireless Charger', 24.99, false),
    ('PRD-100015', 'Desk Lamp LED', 34.49, true);
