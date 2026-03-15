-- Disable foreign key checks (MariaDB equivalent of REFERENTIAL_INTEGRITY)
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE drink_item_available_customizations;
TRUNCATE TABLE order_item_customizations;
TRUNCATE TABLE order_item;
TRUNCATE TABLE saved_order;
TRUNCATE TABLE orders;
TRUNCATE TABLE menu_items;
TRUNCATE TABLE customization_option;
TRUNCATE TABLE users;

SET FOREIGN_KEY_CHECKS = 1;

ALTER TABLE orders AUTO_INCREMENT = 10;
ALTER TABLE order_item AUTO_INCREMENT = 20;
ALTER TABLE menu_items AUTO_INCREMENT = 1;
ALTER TABLE customization_option AUTO_INCREMENT = 1;
ALTER TABLE saved_order AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;