import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';

import { CreateTransactionRequest, RejectTransactionRequest, Transaction } from './transaction.interface';

@Injectable({
  providedIn: 'root'
})
export class TransactionService {

  private readonly apiUrl = `${environment.apiUrl}/account-requests`;

  constructor(private http: HttpClient) {
  }

  getAll(): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(this.apiUrl);
  }

  getById(id: number): Observable<Transaction> {
    return this.http.get<Transaction>(
      `${this.apiUrl}/${id}`
    );
  }

  getByCustomer(
    customerId: number
  ): Observable<Transaction[]> {

    return this.http.get<Transaction[]>(
      `${this.apiUrl}/customer/${customerId}`
    );
  }

  create(
    request: CreateTransactionRequest
  ): Observable<Transaction> {

    return this.http.post<Transaction>(
      this.apiUrl,
      request
    );
  }

  approve(id: number): Observable<Transaction> {
    return this.http.patch<Transaction>(
      `${this.apiUrl}/${id}/approve`,
      {}
    );
  }

  reject(
    id: number,
    reason: string
  ): Observable<Transaction> {

    const request: RejectTransactionRequest = {
      reason
    };

    return this.http.patch<Transaction>(
      `${this.apiUrl}/${id}/reject`,
      request
    );
  }
  
}