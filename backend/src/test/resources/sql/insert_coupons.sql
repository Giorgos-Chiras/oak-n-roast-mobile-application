INSERT INTO coupons (id, name, description, type, redemption_description, valid, expiry_date)
VALUES (1, '10% Off Any Drink', 'Enjoy 10% off any coffee or tea', 'PERCENTAGE', '10% discount on any beverage', TRUE,
        '2035-12-31'),
       (2, '$2 Off', 'Save $2 on your next order', 'FIXED', '$2 off total purchase', TRUE, NULL),
       (3, 'Free Pastry', 'Free pastry with any drink purchase', 'FREE_REWARD',
        'Free pastry of choice (valid with drink)', TRUE, '2025-06-30'),
       (4, 'BOGO Coffee', 'Buy one coffee, get one free', 'OTHER', 'Free coffee of equal or lesser value', TRUE,
        '2025-09-30'),
       (5, 'Expired Espresso Deal', '20% off espresso drinks', 'PERCENTAGE', '20% discount on espresso beverages', TRUE,
        '2024-12-31'),
       (6, 'Invalid Coupon', '$1 off any item', 'FIXED', '$1 discount', FALSE, NULL);