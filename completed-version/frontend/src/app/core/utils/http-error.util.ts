import { HttpErrorResponse } from '@angular/common/http';

import { ApiError } from '../interfaces/api-error.interface';

export function getApiErrorMessage(
    error: unknown,
    fallbackMessage: string
): string {

    if (!(error instanceof HttpErrorResponse))
        return fallbackMessage;

    const apiError = error.error as Partial<ApiError> | null;

    const validationErrors = Object.values(
        apiError?.validationErrors ?? {}
    );

    if (validationErrors.length > 0)
        return validationErrors.join(' ');

    if (apiError?.message?.trim())
        return apiError.message;

    if (
        typeof error.error === 'string' &&
        error.error.trim()
    ) {
        return error.error;
    }

    return fallbackMessage;
}