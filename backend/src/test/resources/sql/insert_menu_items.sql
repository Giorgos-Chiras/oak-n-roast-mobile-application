INSERT INTO menu_items
(id, dtype, base_price, category, description, name, active_status, image_path)
VALUES
    (1, 'DRINK_ITEM', 3.50, 'COLD_BEVERAGES', 'Freshly squeezed Cypriot oranges', 'Fresh Orange Juice', TRUE, 'defaults/default-drink.png'),
    (2, 'DRINK_ITEM', 3.00, 'COLD_BEVERAGES', 'Traditional lemonade with fresh mint', 'Cypriot Lemonade', TRUE, 'defaults/default-drink.png'),
    (3, 'DRINK_ITEM', 2.80, 'COLD_BEVERAGES', 'Sparkling water with a twist of lime', 'Sparkling Lime', TRUE, 'defaults/default-drink.png'),

    (4, 'DRINK_ITEM', 4.20, 'COLD_COFFEES', 'Double espresso shaken with ice and milk foam', 'Freddo Cappuccino', TRUE, 'defaults/default-drink.png'),
    (5, 'DRINK_ITEM', 3.90, 'COLD_COFFEES', 'Double espresso shaken with ice', 'Freddo Espresso', TRUE, 'defaults/default-drink.png'),
    (6, 'DRINK_ITEM', 4.50, 'COLD_COFFEES', 'Cold brew steeped for 12 hours, served over ice', 'Cold Brew', TRUE, 'defaults/default-drink.png'),
    (7, 'DRINK_ITEM', 4.00, 'COLD_COFFEES', 'Espresso with chilled milk and ice', 'Iced Latte', TRUE, 'defaults/default-drink.png'),

    (8, 'DRINK_ITEM', 2.50, 'HOT_BEVERAGES', 'Traditional Cypriot coffee boiled in a briki', 'Cypriot Coffee', TRUE, 'defaults/default-drink.png'),
    (9, 'DRINK_ITEM', 3.20, 'HOT_BEVERAGES', 'Strong Greek-style coffee', 'Greek Coffee', TRUE, 'defaults/default-drink.png'),
    (10, 'DRINK_ITEM', 3.50, 'HOT_BEVERAGES', 'Rich hot chocolate topped with whipped cream', 'Hot Chocolate', TRUE, 'defaults/default-drink.png'),
    (11, 'DRINK_ITEM', 2.80, 'HOT_BEVERAGES', 'Selection of premium loose-leaf tea', 'Hot Tea', TRUE, 'defaults/default-drink.png'),

    (12, 'DRINK_ITEM', 3.00, 'HOT_COFFEES', 'Single shot of espresso', 'Espresso', TRUE, 'defaults/default-drink.png'),
    (13, 'DRINK_ITEM', 3.50, 'HOT_COFFEES', 'Espresso with steamed milk', 'Latte', TRUE, 'defaults/default-drink.png'),
    (14, 'DRINK_ITEM', 3.80, 'HOT_COFFEES', 'Espresso with equal parts steamed milk and foam', 'Cappuccino', TRUE, 'defaults/default-drink.png'),
    (15, 'DRINK_ITEM', 4.00, 'HOT_COFFEES', 'Espresso with hot water', 'Americano', TRUE, 'defaults/default-drink.png'),

    (16, 'MENU_ITEM', 2.50, 'PASTRIES', 'Buttery, flaky croissant', 'Croissant', TRUE, 'defaults/default-food.png'),
    (17, 'MENU_ITEM', 3.00, 'PASTRIES', 'Traditional Cypriot cheese pie', 'Halloumi Pie', TRUE, 'defaults/default-food.png'),
    (18, 'MENU_ITEM', 2.80, 'PASTRIES', 'Spinach and feta pie', 'Spanakopita', FALSE, 'defaults/default-food.png'),

    (19, 'MENU_ITEM', 4.50, 'SANDWICHES', 'Grilled halloumi with tomato and mint in pita', 'Halloumi Sandwich', TRUE, 'defaults/default-food.png'),
    (20, 'MENU_ITEM', 5.00, 'SANDWICHES', 'Chicken gyros with tzatziki', 'Chicken Gyros', FALSE, 'defaults/default-food.png'),

    (21, 'MENU_ITEM', 2.00, 'REFRESHMENTS', 'Chilled bottled water', 'Bottled Water', TRUE, 'defaults/default-food.png'),
    (22, 'MENU_ITEM', 2.50, 'REFRESHMENTS', 'Traditional Cypriot lemonade', 'Homemade Lemonade', TRUE, 'defaults/default-food.png'),

    (23, 'MENU_ITEM', 1.50, 'OTHER', 'Pack of biscuits', 'Biscuits', FALSE, 'defaults/default-food.png');