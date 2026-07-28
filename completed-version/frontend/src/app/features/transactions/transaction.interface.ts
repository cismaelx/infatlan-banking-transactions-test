export type TransactionType =
    | 'CREDIT'
    | 'DEBIT'
    | 'TRANSFER';

export interface BankTransaction {
    id: number;
    reference: string;
    transactionType: TransactionType;
    amount: number;

    sourceAccountId: number | null;
    sourceAccountNumber: string | null;
    sourceBalanceBefore: number | null;
    sourceBalanceAfter: number | null;

    destinationAccountId: number | null;
    destinationAccountNumber: string | null;
    destinationBalanceBefore: number | null;
    destinationBalanceAfter: number | null;

    description: string | null;

    performedById: number;
    performedByName: string;

    createdAt: string;
}

export interface CreditRequest {
    accountId: number;
    amount: number;
    description: string | null;
}

export interface DebitRequest {
    accountId: number;
    amount: number;
    description: string | null;
}

export interface TransferRequest {
    sourceAccountId: number;
    destinationAccountId: number;
    amount: number;
    description: string | null;
}