import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Customer } from '../customer.interface';
import { CustomerService } from '../customer.service';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './customer-list.component.html',
  styleUrls: ['./customer-list.component.scss']
})
export class CustomerListComponent implements OnInit {

  customers: Customer[] = [];
  search = '';
  loading = false;
  errorMessage = '';

  constructor(
    private customerService: CustomerService
  ) {
  }

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.loading = true;
    this.errorMessage = '';

    this.customerService.getAll(this.search).subscribe({
      next: response => {
        this.customers = response;
        this.loading = false;
      },
      error: error => {
        console.error(error);
        this.errorMessage =
          'No se pudieron cargar los clientes.';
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

    this.customerService
      .deactivate(customer.id)
      .subscribe({
        next: () => {
          this.loadCustomers();
        },
        error: error => {
          console.error(error);
          alert('No se pudo dar de baja al cliente.');
        }
      });
  }
  
}