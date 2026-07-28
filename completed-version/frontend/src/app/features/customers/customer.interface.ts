export interface Customer {
    id: number;

    code: string;
    identityNumber: string;
    fullName: string;

    phoneNumber: string | null;
    email: string | null;
    address: string | null;

    active: boolean;

    createdAt: string;
    updatedAt: string | null;
}

export interface CreateCustomerRequest {
    code: string;
    identityNumber: string;
    fullName: string;

    phoneNumber: string | null;
    email: string | null;
    address: string | null;
}

export interface UpdateCustomerRequest {
    identityNumber: string;
    fullName: string;

    phoneNumber: string | null;
    email: string | null;
    address: string | null;
}