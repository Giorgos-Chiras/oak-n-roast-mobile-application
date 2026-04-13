INSERT INTO orders (
    id,
    user_id,
    final_amount,
    order_status,
    created_at,
    pickup_time
) VALUES
      (
          1,
          1,
          4.50,
          'COMPLETED',
          '2025-02-26 09:00:00',
          '2025-02-26 09:20:00'
      ),
      (
          2,
          1,
          5.20,
          'CANCELLED',
          '2025-02-26 11:00:00',
          '2025-02-26 11:20:00'
      );