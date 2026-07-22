CREATE TABLE account_requests(
	id				BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	code			VARCHAR(8) NOT NULL UNIQUE,
	request_date	TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	status			VARCHAR(20) NOT NULL,
	observations	VARCHAR(500),
	updated_at		TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	
	registered_by	BIGINT NOT NULL,
	customer_id		BIGINT NOT NULL,
	account_id		BIGINT NOT NULL,
	
	CONSTRAINT fk_request_administrator
		FOREIGN KEY(registered_by)
		REFERENCES administrators(id),
		
	CONSTRAINT fk_request_customer
		FOREIGN KEY(customer_id)
		REFERENCES customers(id),
		
	CONSTRAINT fk_request_account
		FOREIGN KEY(account_id)
		REFERENCES accounts(id),
		
	CONSTRAINT chk_request_status
		CHECK (status IN ('APPROVED', 'PENDING', 'REJECTED')),
		
	CONSTRAINT chk_product_request_code
		CHECK(code ~ '^[A-Z]{3}-[0-9]{4}$')
);