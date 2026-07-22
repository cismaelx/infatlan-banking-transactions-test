export interface Customer {
    id: number;
    code: string;
    identityNumber: string;
    fullName: string;
    phoneNumber: string;
    email: string;
    address: string;
    registrationDate: string;
    active: boolean;
}

export interface CreateCustomerRequest {
    code: string;
    identityNumber: string;
    fullName: string;
    phoneNumber: string;
    email: string;
    address: string;
}