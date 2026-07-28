export type AccountType =
    | 'SAVINGS'
    | 'CHECKING';

export type AccountCurrency =
    | 'HNL'
    | 'USD';

export interface Account {
    id: number;
    accountNumber: string;

    customerId: number;
    customerCode: string;
    customerFullName: string;

    accountType: AccountType;
    balance: number;
    accountCurrency: AccountCurrency;

    description: string | null;
    active: boolean;

    createdAt: string;
    updatedAt: string | null;
}

export interface AccountApiResponse {
    id: number;
    accountNumber: string;

    cutomerId: number;
    customerCode: string;
    customerFullName: string;

    accountType: AccountType;
    balance: number;
    accountCurrency: AccountCurrency;

    description: string | null;
    active: boolean;

    createdAt: string;
    updatedAt: string | null;
}

export interface CreateAccountRequest {
    accountNumber: string;
    customerId: number;
    accountType: AccountType;
    description: string | null;
}

export interface UpdateAccountRequest {
    accountType: AccountType;
    description: string | null;
}