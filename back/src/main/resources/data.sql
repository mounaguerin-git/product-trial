/*========== PRODUCTS ==========*/
INSERT INTO products (
    id, code, name, description, image, category, price,
    internal_reference, shell_id, inventory_status, rating, created_at, updated_at
) VALUES
      (1000, 'f230fh0g3', 'Bamboo Watch', 'Product Description', 'bamboo-watch.jpg', 'Accessories', 65.00,
       'REF-123-456', 15, 'INSTOCK', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1001, 'nvklal433', 'Black Watch', 'Product Description', 'black-watch.jpg', 'Accessories', 72.00,
       'REF-123-456', 15, 'INSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1002, 'zz21cz3c1', 'Blue Band', 'Product Description', 'blue-band.jpg', 'Fitness', 79.00,
       'REF-123-456', 15, 'LOWSTOCK', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1003, '244wgerg2', 'Blue T-Shirt', 'Product Description', 'blue-t-shirt.jpg', 'Clothing', 29.00,
       'REF-123-456', 15, 'INSTOCK', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1004, 'h456wer53', 'Bracelet', 'Product Description', 'bracelet.jpg', 'Accessories', 15.00,
       'REF-123-456', 15, 'INSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1005, 'av2231fwg', 'Brown Purse', 'Product Description', 'brown-purse.jpg', 'Accessories', 120.00,
       'REF-123-456', 15, 'OUTOFSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1006, 'bib36pfvm', 'Chakra Bracelet', 'Product Description', 'chakra-bracelet.jpg', 'Accessories', 32.00,
       'REF-123-456', 15, 'LOWSTOCK', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1007, 'mbvjkgip5', 'Galaxy Earrings', 'Product Description', 'galaxy-earrings.jpg', 'Accessories', 34.00,
       'REF-123-456', 15, 'INSTOCK', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1008, 'vbb124btr', 'Game Controller', 'Product Description', 'game-controller.jpg', 'Electronics', 99.00,
       'REF-123-456', 15, 'LOWSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1009, 'cm230f032', 'Gaming Set', 'Product Description', 'gaming-set.jpg', 'Electronics', 299.00,
       'REF-123-456', 15, 'INSTOCK', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1010, 'plb34234v', 'Gold Phone Case', 'Product Description', 'gold-phone-case.jpg', 'Accessories', 24.00,
       'REF-123-456', 15, 'OUTOFSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1011, '4920nnc2d', 'Green Earbuds', 'Product Description', 'green-earbuds.jpg', 'Electronics', 89.00,
       'REF-123-456', 15, 'INSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1012, '250vm23cc', 'Green T-Shirt', 'Product Description', 'green-t-shirt.jpg', 'Clothing', 49.00,
       'REF-123-456', 15, 'INSTOCK', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1013, 'fldsmn31b', 'Grey T-Shirt', 'Product Description', 'grey-t-shirt.jpg', 'Clothing', 48.00,
       'REF-123-456', 15, 'OUTOFSTOCK', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1014, 'waas1x2as', 'Headphones', 'Product Description', 'headphones.jpg', 'Electronics', 175.00,
       'REF-123-456', 15, 'LOWSTOCK', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1015, 'vb34btbg5', 'Light Green T-Shirt', 'Product Description', 'light-green-t-shirt.jpg', 'Clothing', 49.00,
       'REF-123-456', 15, 'INSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1016, 'k8l6j58jl', 'Lime Band', 'Product Description', 'lime-band.jpg', 'Fitness', 79.00,
       'REF-123-456', 15, 'INSTOCK', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1017, 'v435nn85n', 'Mini Speakers', 'Product Description', 'mini-speakers.jpg', 'Clothing', 85.00,
       'REF-123-456', 15, 'INSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1018, '09zx9c0zc', 'Painted Phone Case', 'Product Description', 'painted-phone-case.jpg', 'Accessories', 56.00,
       'REF-123-456', 15, 'INSTOCK', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1019, 'mnb5mb2m5', 'Pink Band', 'Product Description', 'pink-band.jpg', 'Fitness', 79.00,
       'REF-123-456', 15, 'INSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1020, 'r23fwf2w3', 'Pink Purse', 'Product Description', 'pink-purse.jpg', 'Accessories', 110.00,
       'REF-123-456', 15, 'OUTOFSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1021, 'pxpzczo23', 'Purple Band', 'Product Description', 'purple-band.jpg', 'Fitness', 79.00,
       'REF-123-456', 15, 'LOWSTOCK', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1022, '2c42cb5cb', 'Purple Gemstone Necklace', 'Product Description', 'purple-gemstone-necklace.jpg', 'Accessories', 45.00,
       'REF-123-456', 15, 'INSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1023, '5k43kkk23', 'Purple T-Shirt', 'Product Description', 'purple-t-shirt.jpg', 'Clothing', 49.00,
       'REF-123-456', 15, 'LOWSTOCK', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1024, 'lm2tny2k4', 'Shoes', 'Product Description', 'shoes.jpg', 'Clothing', 64.00,
       'REF-123-456', 15, 'INSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1025, 'nbm5mv45n', 'Sneakers', 'Product Description', 'sneakers.jpg', 'Clothing', 78.00,
       'REF-123-456', 15, 'INSTOCK', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1026, 'zx23zc42c', 'Teal T-Shirt', 'Product Description', 'teal-t-shirt.jpg', 'Clothing', 49.00,
       'REF-123-456', 15, 'LOWSTOCK', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1027, 'acvx872gc', 'Yellow Earbuds', 'Product Description', 'yellow-earbuds.jpg', 'Electronics', 89.00,
       'REF-123-456', 15, 'INSTOCK', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1028, 'tx125ck42', 'Yoga Mat', 'Product Description', 'yoga-mat.jpg', 'Fitness', 20.00,
       'REF-123-456', 15, 'INSTOCK', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

      (1029, 'gwuby345v', 'Yoga Set', 'Product Description', 'yoga-set.jpg', 'Fitness', 20.00,
       'REF-123-456', 15, 'INSTOCK', 8, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);


ALTER TABLE products ALTER COLUMN id RESTART WITH 2000;