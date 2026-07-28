import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { Customer } from '../customer.interface';
import { CustomerService } from '../customer.service';

@Component({
  selector: 'app-customer-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink
  ],
  templateUrl: './customer-detail.component.html',
  styleUrls: ['./customer-detail.component.scss']
})
export class CustomerDetailComponent implements OnInit {

  customer?: Customer;
  loading = true;
  errorMessage = '';

  constructor(
    private activatedRoute: ActivatedRoute,
    private customerService: CustomerService
  ) {
  }

  ngOnInit(): void {
    const id = Number(
      this.activatedRoute.snapshot.paramMap.get('id')
    );

    this.customerService.getById(id).subscribe({
      next: response => {
        this.customer = response;
        this.loading = false;
      },
      error: error => {
        console.error(error);
        this.errorMessage =
          'No se pudo cargar el cliente.';
        this.loading = false;
      }
    });
  }
  
}