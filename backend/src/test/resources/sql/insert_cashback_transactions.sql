INSERT INTO cashback_transactions (id,
                                   cashback_account_id,
                                   customer_user_id,
                                   cashier_user_id,
                                   type,
                                   lookup_method,
                                   amount,
                                   order_total,
                                   cashback_rate_used,
                                   created_at)
VALUES (1, 1, 1, 2, 'EARN', 'PHONE', 1.00, 10.00, 0.10, NOW()),
       (2, 1, 1, 2, 'REDEEM', 'PHONE', 2.00, 5.00, NULL, NOW()),
       (3, 2, 2, 1, 'EARN', 'QR', 2.00, 20.00, 0.10, NOW()),
       (4, 2, 2, 1, 'REDEEM', 'QR', 1.00, 10.00, NULL, NOW());