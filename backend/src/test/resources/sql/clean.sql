SET REFERENTIAL_INTEGRITY FALSE;

TRUNCATE TABLE drink_item_available_customizations;
TRUNCATE TABLE order_item_customizations;
TRUNCATE TABLE order_item;
TRUNCATE TABLE orders;
TRUNCATE TABLE menu_items;
TRUNCATE TABLE customization_option;

SET REFERENTIAL_INTEGRITY TRUE;