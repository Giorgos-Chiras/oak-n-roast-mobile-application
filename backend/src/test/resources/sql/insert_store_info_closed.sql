INSERT INTO store_info (
    id,
    name,
    address,
    opening_hours,
    cashback_rate,
    phone_number,
    email_address,
    status_override,
    override_date
)
VALUES (
           1,
           'Oak n Roast',
           'Archiepiskopou Makariou III',
           'Mon-Fri 06:00-17:00, Sat 07:00-17:00, Sun 08:00-14:00',
           5.0,
           '+35799111222',
           'info@oaknroast.com',
           'FORCE_CLOSED',
           CURRENT_DATE
       );