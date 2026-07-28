import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

import { Observable, map } from 'rxjs';

import {
  Account,
  AccountApiResponse,
  CreateAccountRequest,
  UpdateAccountRequest
} from './account.interface';

import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AccountService {

  private readonly apiUrl =
    `${environment.apiUrl}/accounts`;

  constructor(
    private readonly http: HttpClient
  ) {
  }

  getAll(): Observable<Account[]> {
    return this.http
      .get<AccountApiResponse[]>(this.apiUrl)
      .pipe(
        map(accounts =>
          accounts.map(account =>
            this.mapAccount(account)
          )
        )
      );
  }

  getById(id: number): Observable<Account> {
    return this.http
      .get<AccountApiResponse>(
        `${this.apiUrl}/${id}`
      )
      .pipe(
        map(account =>
          this.mapAccount(account)
        )
      );
  }

  getByCustomerId(
    customerId: number
  ): Observable<Account[]> {

    return this.http
      .get<AccountApiResponse[]>(
        `${this.apiUrl}/customer/${customerId}`
      )
      .pipe(
        map(accounts =>
          accounts.map(account =>
            this.mapAccount(account)
          )
        )
      );
  }

  create(
    request: CreateAccountRequest
  ): Observable<Account> {

    return this.http
      .post<AccountApiResponse>(
        this.apiUrl,
        request
      )
      .pipe(
        map(account =>
          this.mapAccount(account)
        )
      );
  }

  update(
    id: number,
    request: UpdateAccountRequest
  ): Observable<Account> {

    return this.http
      .put<AccountApiResponse>(
        `${this.apiUrl}/${id}`,
        request
      )
      .pipe(
        map(account =>
          this.mapAccount(account)
        )
      );
  }

  deactivate(id: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/${id}/deactivate`,
      {}
    );
  }

  private mapAccount(
    response: AccountApiResponse
  ): Account {

    return {
      id: response.id,
      accountNumber: response.accountNumber,

      customerId: response.cutomerId,
      customerCode: response.customerCode,
      customerFullName:
        response.customerFullName,

      accountType: response.accountType,
      balance: response.balance,
      accountCurrency:
        response.accountCurrency,

      description: response.description,
      active: response.active,

      createdAt: response.createdAt,
      updatedAt: response.updatedAt
    };
  }
}