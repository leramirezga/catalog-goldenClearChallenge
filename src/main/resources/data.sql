-- ============================================================
-- Sample data. Loaded on application startup.
-- ============================================================

-- Users
INSERT INTO users (id, name) VALUES (1, 'Ana');
INSERT INTO users (id, name) VALUES (2, 'Bruno');
INSERT INTO users (id, name) VALUES (3, 'Carla');

-- Items
INSERT INTO item (id, title) VALUES (1, 'Teclado mecánico');
INSERT INTO item (id, title) VALUES (2, 'Mouse inalámbrico');
INSERT INTO item (id, title) VALUES (3, 'Monitor 4K');
INSERT INTO item (id, title) VALUES (4, 'Cable USB');   -- no reviews => rating 0

-- Reviews (rating from 1 to 5)
-- Teclado: (5, 4, 3) => average 4.0
INSERT INTO review (id, rating, user_id, item_id) VALUES (1, 5, 1, 1);
INSERT INTO review (id, rating, user_id, item_id) VALUES (2, 4, 2, 1);
INSERT INTO review (id, rating, user_id, item_id) VALUES (3, 3, 3, 1);

-- Mouse: (2, 1) => average 1.5
INSERT INTO review (id, rating, user_id, item_id) VALUES (4, 2, 1, 2);
INSERT INTO review (id, rating, user_id, item_id) VALUES (5, 1, 2, 2);

-- Monitor: (5, 5, 5) => average 5.0
INSERT INTO review (id, rating, user_id, item_id) VALUES (6, 5, 1, 3);
INSERT INTO review (id, rating, user_id, item_id) VALUES (7, 5, 2, 3);
INSERT INTO review (id, rating, user_id, item_id) VALUES (8, 5, 3, 3);

-- Cable USB: no reviews
