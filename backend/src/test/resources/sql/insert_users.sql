INSERT INTO users (id,username, email, phone_number, role, status, created_at, disabled_at)
VALUES
    (1,'john_doe', 'john.doe@email.com', '+35799123456', 'CUSTOMER', 'ACTIVE', '2025-02-25 09:10:00', NULL),

    (2,'anna_smith', 'anna.smith@email.com', '+35799123457', 'CUSTOMER', 'ACTIVE', '2025-02-25 09:20:00', NULL),

    (3,'michael_brown', 'michael.brown@email.com', '+35799123458', 'CUSTOMER', 'ACTIVE', '2025-02-25 09:30:00', NULL),

    (4,'admin_user', 'admin@email.com', '+35799123459', 'ADMIN', 'ACTIVE', '2025-02-25 09:40:00', NULL),

    (5,'disabled_user', 'disabled@email.com', '+35799123460', 'CUSTOMER', 'DISABLED', '2025-02-25 09:50:00', '2025-03-01 12:00:00');