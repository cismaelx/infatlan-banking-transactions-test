import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import {
  CreateCustomerRequest,
  UpdateCustomerRequest
} from '../customer.interface';

import { CustomerService } from '../customer.service';
import { getApiErrorMessage } from '../../../core/utils/http-error.util';

interface CustomerFormData {
  code: string;
  identityNumber: string;
  fullName: string;
  phoneNumber: string;
  email: string;
  address: string;
}

@Component({
  selector: 'app-customer-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './customer-form.component.html',
  styleUrl: './customer-form.component.scss'
})
export class CustomerFormComponent implements OnInit {

  customerId: number | null = null;

  isEditMode = false;
  loading = false;
  saving = false;

  errorMessage = '';

  customer: CustomerFormData = {
    code: '',
    identityNumber: '',
    fullName: '',
    phoneNumber: '',
    email: '',
    address: ''
  };

  constructor(
    private readonly activatedRoute: ActivatedRoute,
    private readonly router: Router,
    private readonly customerService: CustomerService
  ) {
  }

  ngOnInit(): void {
    const idParameter =
      this.activatedRoute.snapshot.paramMap.get('id');

    if (!idParameter)
      return;

    const id = Number(idParameter);

    if (!Number.isInteger(id) || id <= 0) {
      this.errorMessage =
        'El identificador del cliente no es válido.';

      return;
    }

    this.customerId = id;
    this.isEditMode = true;

    this.loadCustomer();
  }

  private loadCustomer(): void {
    if (this.customerId === null)
      return;

    this.loading = true;
    this.errorMessage = '';

    this.customerService
      .getById(this.customerId)
      .subscribe({
        next: customer => {
          this.customer = {
            code: customer.code,
            identityNumber: customer.identityNumber,
            fullName: customer.fullName,
            phoneNumber: customer.phoneNumber ?? '',
            email: customer.email ?? '',
            address: customer.address ?? ''
          };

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

  save(form: NgForm): void {
    if (form.invalid) {
      form.control.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    if (this.isEditMode)
      this.updateCustomer();
    else
      this.createCustomer();
  }

  private createCustomer(): void {
    const request: CreateCustomerRequest = {
      code: this.customer.code
        .toUpperCase()
        .trim(),

      identityNumber:
        this.customer.identityNumber.trim(),

      fullName:
        this.customer.fullName.trim(),

      phoneNumber:
        this.normalizeOptionalText(
          this.customer.phoneNumber
        ),

      email:
        this.normalizeOptionalText(
          this.customer.email.toLowerCase()
        ),

      address:
        this.normalizeOptionalText(
          this.customer.address
        )
    };

    this.customerService.create(request).subscribe({
      next: customer => {
        this.router.navigate([
          '/customers',
          customer.id
        ]);
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudo crear el cliente.'
        );

        this.saving = false;
      }
    });
  }

  private updateCustomer(): void {
    if (this.customerId === null) {
      this.saving = false;
      return;
    }

    const request: UpdateCustomerRequest = {
      identityNumber:
        this.customer.identityNumber.trim(),

      fullName:
        this.customer.fullName.trim(),

      phoneNumber:
        this.normalizeOptionalText(
          this.customer.phoneNumber
        ),

      email:
        this.normalizeOptionalText(
          this.customer.email.toLowerCase()
        ),

      address:
        this.normalizeOptionalText(
          this.customer.address
        )
    };

    this.customerService
      .update(this.customerId, request)
      .subscribe({
        next: customer => {
          this.router.navigate([
            '/customers',
            customer.id
          ]);
        },
        error: error => {
          this.errorMessage = getApiErrorMessage(
            error,
            'No se pudo actualizar el cliente.'
          );

          this.saving = false;
        }
      });
  }

  private normalizeOptionalText(
    value: string
  ): string | null {

    const normalizedValue = value.trim();

    return normalizedValue || null;
  }
}