import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  BankTransaction,
  CreditRequest,
  DebitRequest,
  TransferRequest
} from './transaction.interface';

import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class TransactionService {

  private readonly apiUrl =
    `${environment.apiUrl}/transactions`;

  constructor(
    private readonly http: HttpClient
  ) {
  }

  getAll(): Observable<BankTransaction[]> {
    return this.http.get<BankTransaction[]>(
      this.apiUrl
    );
  }

  getById(id: number): Observable<BankTransaction> {
    return this.http.get<BankTransaction>(
      `${this.apiUrl}/${id}`
    );
  }

  getByAccountId(
    accountId: number
  ): Observable<BankTransaction[]> {

    return this.http.get<BankTransaction[]>(
      `${this.apiUrl}/account/${accountId}`
    );
  }

  credit(
    request: CreditRequest
  ): Observable<BankTransaction> {

    return this.http.post<BankTransaction>(
      `${this.apiUrl}/credit`,
      request
    );
  }

  debit(
    request: DebitRequest
  ): Observable<BankTransaction> {

    return this.http.post<BankTransaction>(
      `${this.apiUrl}/debit`,
      request
    );
  }

  transfer(
    request: TransferRequest
  ): Observable<BankTransaction> {

    return this.http.post<BankTransaction>(
      `${this.apiUrl}/transfer`,
      request
    );
  }
}