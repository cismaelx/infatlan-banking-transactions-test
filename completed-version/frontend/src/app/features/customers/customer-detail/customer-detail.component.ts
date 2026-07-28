import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { Customer } from '../customer.interface';
import { CustomerService } from '../customer.service';
import { getApiErrorMessage } from '../../../core/utils/http-error.util';

@Component({
  selector: 'app-customer-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink
  ],
  templateUrl: './customer-detail.component.html',
  styleUrl: './customer-detail.component.scss'
})
export class CustomerDetailComponent implements OnInit {

  customer?: Customer;

  loading = true;
  deactivating = false;

  errorMessage = '';

  constructor(
    private readonly activatedRoute: ActivatedRoute,
    private readonly customerService: CustomerService
  ) {
  }

  ngOnInit(): void {
    const id = Number(
      this.activatedRoute.snapshot.paramMap.get('id')
    );

    if (!Number.isInteger(id) || id <= 0) {
      this.errorMessage =
        'El identificador del cliente no es válido.';

      this.loading = false;
      return;
    }

    this.loadCustomer(id);
  }

  private loadCustomer(id: number): void {
    this.loading = true;
    this.errorMessage = '';

    this.customerService.getById(id).subscribe({
      next: customer => {
        this.customer = customer;
        this.loading = false;
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudo cargar el cliente.'
        );

        this.loading = false;
      }
    });
  }

  deactivate(): void {
    if (!this.customer || !this.customer.active)
      return;

    const confirmed = confirm(
      `¿Desea dar de baja a ${this.customer.fullName}?`
    );

    if (!confirmed)
      return;

    this.deactivating = true;
    this.errorMessage = '';

    this.customerService
      .deactivate(this.customer.id)
      .subscribe({
        next: () => {
          if (this.customer)
            this.customer.active = false;

          this.deactivating = false;
        },
        error: error => {
          this.errorMessage = getApiErrorMessage(
            error,
            'No se pudo dar de baja al cliente.'
          );

          this.deactivating = false;
        }
      });
  }
}