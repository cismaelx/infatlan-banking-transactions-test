CREATE TABLE accounts(
	id					BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	
	account_number		VARCHAR(20) NOT NULL UNIQUE,
	customer_id			BIGINT NOT NULL,
	account_type		VARCHAR(20) NOT NULL,
	balance				NUMERIC(19, 2) NOT NULL DEFAULT 0.00,
	currency			VARCHAR(3) NOT NULL DEFAULT 'HNL',
	description			VARCHAR(250),
	active				BOOLEAN NOT NULL DEFAULT TRUE,
	
	created_at			TIMESTAMPTZ NOT NULL DEFAULT NOW(),
	updated_at			TIMESTAMPTZ,
	
	CONSTRAINT fk_account_customer
		FOREIGN KEY(customer_id)
		REFERENCES customers(id)
		ON UPDATE RESTRICT
		ON DELETE RESTRICT,
	
	CONSTRAINT chk_account_number
		CHECK(account_number ~ '^[0-9]{10,20}$'),
	
	CONSTRAINT chk_account_type
		CHECK(account_type IN ('SAVINGS', 'CHECKING')),
		
	CONSTRAINT chk_account_balance
		CHECK(balance >= 0),
		
	CONSTRAINT chk_account_currency
		CHECK(currency IN ('HNL'))
);

CREATE INDEX idx_accounts_custumer_id
ON accounts(customer_id);

CREATE INDEX idx_accounts_active
ON accounts(active);