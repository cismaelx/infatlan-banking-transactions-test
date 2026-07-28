# Modelo entidad-relación

El siguiente diagrama representa la estructura principal de la base de datos del sistema de transacciones bancarias.

```mermaid
erDiagram

    ADMINISTRATORS {
        BIGINT id PK
        VARCHAR code UK
        VARCHAR name
        VARCHAR username UK
        VARCHAR role
        BOOLEAN active
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    CUSTOMERS {
        BIGINT id PK
        VARCHAR code UK
        VARCHAR identity_number UK
        VARCHAR full_name
        VARCHAR phone_number
        VARCHAR email
        VARCHAR address
        BOOLEAN active
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    ACCOUNTS {
        BIGINT id PK
        VARCHAR account_number UK
        BIGINT customer_id FK
        VARCHAR account_type
        NUMERIC balance
        VARCHAR currency
        VARCHAR description
        BOOLEAN active
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    BANK_TRANSACTIONS {
        BIGINT id PK
        VARCHAR reference UK
        VARCHAR transaction_type
        NUMERIC amount
        BIGINT source_account_id FK
        BIGINT destination_account_id FK
        NUMERIC source_balance_before
        NUMERIC source_balance_after
        NUMERIC destination_balance_before
        NUMERIC destination_balance_after
        VARCHAR description
        BIGINT performed_by FK
        TIMESTAMPTZ created_at
    }

    CUSTOMERS ||--o{ ACCOUNTS : owns
    ADMINISTRATORS ||--o{ BANK_TRANSACTIONS : performs
    ACCOUNTS o|--o{ BANK_TRANSACTIONS : source_account
    ACCOUNTS o|--o{ BANK_TRANSACTIONS : destination_account
	
```