CREATE TABLE customers(
	id			BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	
	code				VARCHAR(8) NOT NULL UNIQUE,
	identity_number		VARCHAR(15) NOT NULL UNIQUE,
	full_name			VARCHAR(150) NOT NULL,
	phone_number		VARCHAR(15),
	email				VARCHAR(150),
	address				VARCHAR(250),
	active				BOOLEAN NOT NULL DEFAULT TRUE,
	
	created_at			TIMESTAMPTZ NOT NULL DEFAULT NOW(),
	updated_at			TIMESTAMPTZ,
	
	CONSTRAINT chk_customer_code
		CHECK(code ~ '^[A-Z]{3}-[0-9]{4}$'),
		
	CONSTRAINT chk_customer_identity
		CHECK(identity_number ~ '^[0-9]{4}-[0-9]{4}-[0-9]{5}$')
);