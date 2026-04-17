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
           'Mon-Sun 00:00-23:59',
           5.0,
           '+35799111222',
           'info@oaknroast.com',
           'FORCE_OPEN',
           NULL
       );