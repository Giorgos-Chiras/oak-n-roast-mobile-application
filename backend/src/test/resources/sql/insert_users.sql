INSERT INTO users (
    id,
    full_name,
    email,
    phone_number,
    role,
    status,
    created_at,
    updated_at,
    disabled_at
)
VALUES
    (
        1,
        'John Doe',
        'john.doe@email.com',
        '+35799123456',
        'CUSTOMER',
        'ACTIVE',
        '2025-02-25 09:10:00',
        '2025-02-25 09:10:00',
        NULL
    ),

    (
        2,
        'Anna Smith',
        'anna.smith@email.com',
        '+35799123457',
        'CUSTOMER',
        'ACTIVE',
        '2025-02-25 09:20:00',
        '2025-02-25 09:20:00',
        NULL
    ),

    (
        3,
        'Michael Brown',
        'michael.brown@email.com',
        '+35799123458',
        'CUSTOMER',
        'ACTIVE',
        '2025-02-25 09:30:00',
        '2025-02-25 09:30:00',
        NULL
    ),

    (
        4,
        'Admin User',
        'admin@email.com',
        '+35799123459',
        'ADMIN',
        'ACTIVE',
        '2025-02-25 09:40:00',
        '2025-02-25 09:40:00',
        NULL
    ),

    (
        5,
        'Cashier User',
        'cashier@email.com',
        '+35799123461',
        'CASHIER',
        'ACTIVE',
        '2025-02-25 09:45:00',
        '2025-02-25 09:45:00',
        NULL
    ),

    (
        6,
        'Disabled User',
        'disabled@email.com',
        '+35799123460',
        'CUSTOMER',
        'DISABLED',
        '2025-02-25 09:50:00',
        '2025-03-01 12:00:00',
        '2025-03-01 12:00:00'
    );