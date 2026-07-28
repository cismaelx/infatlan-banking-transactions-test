export type TransactionStatus =
    'PENDING' |
    'APPROVED' |
    'REJECTED';

export interface Transaction {
    id: number;
    code: string;
    requestDate: string;
    status: TransactionStatus;
    observations: string;
    updatedAt: string;

    registeredById: number;
    registeredByName: string;

    customerId: number;
    customerCode: string;
    customerFullName: string;
    customerIdentityNumber: string;

    accountId: number;
    accountCode: string;
    accountName: string;
}

export interface CreateTransactionRequest {
    code: string;
    customerID: number;
    accountID: number;    
    observations: string;
}

export interface RejectTransactionRequest {
    reason: string;
}