import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  CreateCustomerRequest,
  Customer,
  UpdateCustomerRequest
} from './customer.interface';

import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CustomerService {

  private readonly apiUrl =
    `${environment.apiUrl}/customers`;

  constructor(
    private readonly http: HttpClient
  ) {
  }

  getAll(search: string = ''): Observable<Customer[]> {
    let params = new HttpParams();

    const normalizedSearch = search.trim();

    if (normalizedSearch)
      params = params.set('search', normalizedSearch);

    return this.http.get<Customer[]>(
      this.apiUrl,
      { params }
    );
  }

  getActive(): Observable<Customer[]> {
    return this.http.get<Customer[]>(
      `${this.apiUrl}/active`
    );
  }

  getById(id: number): Observable<Customer> {
    return this.http.get<Customer>(
      `${this.apiUrl}/${id}`
    );
  }

  create(
    request: CreateCustomerRequest
  ): Observable<Customer> {
    return this.http.post<Customer>(
      this.apiUrl,
      request
    );
  }

  update(
    id: number,
    request: UpdateCustomerRequest
  ): Observable<Customer> {
    return this.http.put<Customer>(
      `${this.apiUrl}/${id}`,
      request
    );
  }

  deactivate(id: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/${id}/deactivate`,
      {}
    );
  }
}