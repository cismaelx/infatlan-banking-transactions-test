import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule, NgForm} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { CreateCustomerRequest } from '../customer.interface';
import { CustomerService } from '../customer.service';

@Component({
  selector: 'app-customer-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './customer-form.component.html',
  styleUrls: ['./customer-form.component.scss']
})
export class CustomerFormComponent {

  saving = false;
  errorMessage = '';

  customer: CreateCustomerRequest = {
    code: '',
    identityNumber: '',
    fullName: '',
    phoneNumber: '',
    email: '',
    address: ''
  };

  constructor(
    private router: Router,
    private customerService: CustomerService
  ) {
  }

  save(form: NgForm): void {
    if (form.invalid) {
      form.control.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    const request: CreateCustomerRequest = {
      ...this.customer,
      code: this.customer.code.toUpperCase().trim()
    };

    this.customerService.create(request).subscribe({
      next: () => {
        this.router.navigate(['/customers']);
      },
      error: error => {
        console.error(error);

        this.errorMessage =
          error.error?.message ??
          'No se pudo guardar el cliente.';

        this.saving = false;
      }
    });
  }

}