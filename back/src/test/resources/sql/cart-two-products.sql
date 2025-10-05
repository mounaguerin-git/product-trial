INSERT INTO carts (id, client_id)
VALUES (2000, 'client-123');

INSERT INTO cart_items (id, cart_id, product_id, quantity)
VALUES
    (3000, 2000, 1000, 1),
    (3001, 2000, 1001, 2);