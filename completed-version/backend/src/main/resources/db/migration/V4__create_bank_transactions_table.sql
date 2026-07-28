CREATE TABLE bank_transactions(
	id							BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	
	reference					VARCHAR(25) NOT NULL UNIQUE,
	transaction_type			VARCHAR(20) NOT NULL,
	amount						NUMERIC(19, 2) NOT NULL,
	
	source_account_id			BIGINT,
	destination_account_id		BIGINT,
	
	source_balance_before		NUMERIC(19, 2),
	source_balance_after		NUMERIC(19, 2),
	
	destination_balance_before	NUMERIC(19, 2),
	destination_balance_after	NUMERIC(19, 2),
	
	description					VARCHAR(500),
	performed_by				BIGINT NOT NULL,
	created_at					TIMESTAMPTZ NOT NULL DEFAULT NOW(),
	
	CONSTRAINT fk_transaction_source_account
		FOREIGN KEY(source_account_id)
		REFERENCES accounts(id)
		ON UPDATE RESTRICT
		ON DELETE RESTRICT,
		
	CONSTRAINT fk_transaction_destination_account
		FOREIGN KEY(destination_account_id)
		REFERENCES accounts(id)
		ON UPDATE RESTRICT
		ON DELETE RESTRICT,
		
	CONSTRAINT fk_transaction_administrator
		FOREIGN KEY(performed_by)
		REFERENCES administrators(id)
		ON UPDATE RESTRICT
		ON DELETE RESTRICT,
		
	CONSTRAINT chk_transaction_type
		CHECK(transaction_type IN ('CREDIT', 'DEBIT', 'TRANSFER')),
		
	CONSTRAINT chk_transaction_amount
		CHECK(amount > 0),
		
	CONSTRAINT chk_transaction_different_accounts
		CHECK(
			source_account_id IS NULL 
			OR destination_account_id IS NULL
			OR source_account_id <> destination_account_id
		)
);

CREATE INDEX idx_transaction_source_account
ON bank_transactions(source_account_id);

CREATE INDEX idx_transaction_destination_account
ON bank_transactions(destination_account_id);

CREATE INDEX idx_transaction_performed_by
ON bank_transactions(performed_by);

CREATE INDEX idx_transaction_created_at
ON bank_transactions(created_at);

CREATE INDEX idx_transaction_type
ON bank_transactions(transaction_type);