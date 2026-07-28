INSERT INTO customers (
    code,
    identity_number,
    full_name,
    phone_number,
    email,
    address,
    active
) VALUES(
    'CLI-0001',
    '0801-1997-01973',
    'Carlos Ismael Acosta Dominguez',
    '9999-0001',
    'cismaelx@example.com',
    'Tegucigalpa, Honduras',
    TRUE
),
(
    'CLI-0002',
    '0801-2001-05374',
    'Andrea Polet Lopez Reyes',
    '9999-0002',
    'andreapo@example.com',
    'Tegucigalpa, Honduras',
    TRUE
);

INSERT INTO accounts (
    account_number,
    customer_id,
    account_type,
    balance,
    currency,
    description,
    active
) VALUES(
    '1000000001',
    (    	
        SELECT id
        FROM customers
        WHERE code = 'CLI-0001'
    ),
    'SAVINGS',
    0.00,
    'HNL',
    'Cuenta de ahorro principal',
    TRUE
),
(
    '1000000002',
    (
        SELECT id
        FROM customers
        WHERE code = 'CLI-0001'
    ),
    'CHECKING',
    0.00,
    'HNL',
    'Cuenta de cheques',
    TRUE
),
(
    '1000000003',
    (    	
        SELECT id
        FROM customers
        WHERE code = 'CLI-0002'
    ),
    'SAVINGS',
    0.00,
    'HNL',
    'Cuenta de ahorro principal',
    TRUE
);