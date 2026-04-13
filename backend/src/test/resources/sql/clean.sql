SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE drink_item_available_customizations;
TRUNCATE TABLE order_item_customizations;
TRUNCATE TABLE order_item;
TRUNCATE TABLE saved_order;
TRUNCATE TABLE orders;
TRUNCATE TABLE menu_items;
TRUNCATE TABLE customization_option;
TRUNCATE TABLE users;

TRUNCATE TABLE coupon_transactions;
TRUNCATE TABLE users_coupons;
TRUNCATE TABLE coupons;

TRUNCATE TABLE cashback_transactions;
TRUNCATE TABLE cashback_accounts;

TRUNCATE TABLE store_info;

SET FOREIGN_KEY_CHECKS = 1;

ALTER TABLE orders AUTO_INCREMENT = 10;
ALTER TABLE order_item AUTO_INCREMENT = 20;
ALTER TABLE menu_items AUTO_INCREMENT = 1;
ALTER TABLE customization_option AUTO_INCREMENT = 1;
ALTER TABLE saved_order AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;

ALTER TABLE coupons AUTO_INCREMENT = 20;
ALTER TABLE users_coupons AUTO_INCREMENT = 20;
ALTER TABLE coupon_transactions AUTO_INCREMENT = 20;

ALTER TABLE cashback_accounts AUTO_INCREMENT = 1;
ALTER TABLE cashback_transactions AUTO_INCREMENT = 1;

ALTER TABLE store_info AUTO_INCREMENT = 1;

