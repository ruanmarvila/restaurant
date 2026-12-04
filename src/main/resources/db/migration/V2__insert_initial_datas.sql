INSERT INTO restaurant_tables (number, description, capacity) VALUES
    (1, 'Mesa próxima à entrada', 4),
    (2, 'Mesa central', 4),
    (3, 'Mesa próxima à janela', 2),
    (4, 'Mesa família', 6),
    (5, 'Mesa externa', 4);

INSERT INTO product_categories (name) VALUES
    ('Entradas'),
    ('Pratos Principais'),
    ('Bebidas'),
    ('Sobremesas');

INSERT INTO products (category_id, name, description, price, preparation_time_minutes)
SELECT id, 'Batata Frita', 'Porção de batata frita crocante', 28.90, 15
FROM product_categories WHERE name = 'Entradas';

INSERT INTO products (category_id, name, description, price, preparation_time_minutes)
SELECT id, 'X-Burger Artesanal', 'Hambúrguer artesanal com queijo e molho especial', 34.90, 20
FROM product_categories WHERE name = 'Pratos Principais';

INSERT INTO products (category_id, name, description, price, preparation_time_minutes)
SELECT id, 'Filé com Fritas', 'Filé grelhado acompanhado de batatas fritas', 59.90, 30
FROM product_categories WHERE name = 'Pratos Principais';

INSERT INTO products (category_id, name, description, price, preparation_time_minutes)
SELECT id, 'Moqueca', 'Moqueca Capixaba tradicional', 105.90, 45
FROM product_categories WHERE name = 'Pratos Principais';

INSERT INTO products (category_id, name, description, price, preparation_time_minutes)
SELECT id, 'Suco Natural de Laranja', 'Suco natural de laranja', 12.00, 5
FROM product_categories WHERE name = 'Bebidas';

INSERT INTO products (category_id, name, description, price, preparation_time_minutes)
SELECT id, 'Guaraná Antarctica', 'Guaraná Antarctica garrafa PET 2L', 11.50, null
FROM product_categories WHERE name = 'Bebidas';

INSERT INTO products (category_id, name, description, price, preparation_time_minutes)
SELECT id, 'Pudim', 'Pudim tradicional da casa', 14.90, 5
FROM product_categories WHERE name = 'Sobremesas';