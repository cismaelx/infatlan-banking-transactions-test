import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Customer } from '../customer.interface';
import { CustomerService } from '../customer.service';
import { getApiErrorMessage } from '../../../core/utils/http-error.util';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './customer-list.component.html',
  styleUrl: './customer-list.component.scss'
})
export class CustomerListComponent implements OnInit {

  customers: Customer[] = [];

  search = '';
  loading = false;
  errorMessage = '';

  deactivatingCustomerId: number | null = null;

  constructor(
    private readonly customerService: CustomerService
  ) {
  }

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.loading = true;
    this.errorMessage = '';

    this.customerService
      .getAll(this.search)
      .subscribe({
        next: customers => {
          this.customers = customers;
          this.loading = false;
        },
        error: error => {
          this.errorMessage = getApiErrorMessage(
            error,
            'No se pudieron cargar los clientes.'
          );

          this.loading = false;
        }
      });
  }

  clearSearch(): void {
    this.search = '';
    this.loadCustomers();
  }

  deactivate(customer: Customer): void {
    const confirmed = confirm(
      `¿Desea dar de baja a ${customer.fullName}?`
    );

    if (!confirmed)
      return;

    this.errorMessage = '';
    this.deactivatingCustomerId = customer.id;

    this.customerService
      .deactivate(customer.id)
      .subscribe({
        next: () => {
          this.deactivatingCustomerId = null;
          this.loadCustomers();
        },
        error: error => {
          this.errorMessage = getApiErrorMessage(
            error,
            'No se pudo dar de baja al cliente.'
          );

          this.deactivatingCustomerId = null;
        }
      });
  }
}