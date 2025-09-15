-- Sample data for testing the Food Delivery Service
-- Run this script after setting up the database schema

USE food_delivery_db;

-- Insert sample orders
INSERT INTO orders (customer_name, total_amount, order_time, status, created_at) VALUES
('John Doe', 25.99, '2024-01-15 10:30:00', 'PROCESSED', '2024-01-15 10:30:00'),
('Jane Smith', 18.50, '2024-01-15 11:15:00', 'PENDING', '2024-01-15 11:15:00'),
('Mike Johnson', 32.75, '2024-01-15 12:00:00', 'PROCESSED', '2024-01-15 12:00:00'),
('Sarah Wilson', 15.25, '2024-01-15 12:45:00', 'CANCELLED', '2024-01-15 12:45:00'),
('David Brown', 28.90, '2024-01-15 13:30:00', 'DELIVERED', '2024-01-15 13:30:00'),
('Emily Davis', 22.40, '2024-01-15 14:15:00', 'PENDING', '2024-01-15 14:15:00'),
('Chris Miller', 35.60, '2024-01-15 15:00:00', 'PROCESSED', '2024-01-15 15:00:00'),
('Lisa Garcia', 19.80, '2024-01-15 15:45:00', 'PENDING', '2024-01-15 15:45:00'),
('Tom Anderson', 41.20, '2024-01-15 16:30:00', 'PROCESSED', '2024-01-15 16:30:00'),
('Amy Taylor', 16.75, '2024-01-15 17:15:00', 'DELIVERED', '2024-01-15 17:15:00');

-- Insert sample order items
INSERT INTO order_items (order_id, item) VALUES
(1, 'Margherita Pizza'),
(1, 'Caesar Salad'),
(1, 'Coca Cola'),
(2, 'Chicken Burger'),
(2, 'French Fries'),
(2, 'Milkshake'),
(3, 'Pepperoni Pizza'),
(3, 'Garlic Bread'),
(3, 'Beer'),
(4, 'Veggie Wrap'),
(4, 'Soup'),
(5, 'BBQ Ribs'),
(5, 'Coleslaw'),
(5, 'Sweet Tea'),
(6, 'Fish Tacos'),
(6, 'Rice'),
(6, 'Soda'),
(7, 'Steak'),
(7, 'Mashed Potatoes'),
(7, 'Wine'),
(8, 'Pasta'),
(8, 'Garlic Bread'),
(9, 'Seafood Platter'),
(9, 'Salad'),
(9, 'Beer'),
(10, 'Sandwich'),
(10, 'Chips'),
(10, 'Juice');

-- Update some orders with updated_at timestamps
UPDATE orders SET updated_at = '2024-01-15 10:32:15' WHERE id = 1;
UPDATE orders SET updated_at = '2024-01-15 12:02:30' WHERE id = 3;
UPDATE orders SET updated_at = '2024-01-15 12:47:45' WHERE id = 4;
UPDATE orders SET updated_at = '2024-01-15 13:35:20' WHERE id = 5;
UPDATE orders SET updated_at = '2024-01-15 15:05:10' WHERE id = 7;
UPDATE orders SET updated_at = '2024-01-15 16:35:25' WHERE id = 9;
UPDATE orders SET updated_at = '2024-01-15 17:20:40' WHERE id = 10;
