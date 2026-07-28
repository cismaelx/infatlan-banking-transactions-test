CREATE TABLE administrators(
	id			BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
	
	code		VARCHAR(8) NOT NULL UNIQUE,
	name		VARCHAR(120) NOT NULL,
	username	VARCHAR(50) NOT NULL UNIQUE,
	role		VARCHAR(20) NOT NULL,
	active		BOOLEAN NOT NULL DEFAULT TRUE,
	
	created_at	TIMESTAMPTZ NOT NULL DEFAULT NOW(),
	updated_at	TIMESTAMPTZ,
	
	CONSTRAINT chk_administrator_code
		CHECK(code ~ '^[A-Z]{3}-[0-9]{4}$'),
	
	CONSTRAINT chk_administrator_role
		CHECK(role IN('ADMIN', 'OPERATOR'))
);