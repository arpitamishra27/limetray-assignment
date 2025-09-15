-- V2__alter_orders_total_amount.sql
-- Change total_amount from DECIMAL(10,2) to DOUBLE to match entity field type
ALTER TABLE orders
MODIFY COLUMN total_amount DOUBLE NOT NULL;
