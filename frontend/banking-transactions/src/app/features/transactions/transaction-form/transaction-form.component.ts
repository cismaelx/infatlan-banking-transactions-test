import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Customer } from '../../customers/customer.interface';
import { CustomerService } from '../../customers/customer.service';

import { Account } from '../../accounts/account.interface';
import { AccountService } from '../../accounts/account.service';

import { TransactionService } from '../transaction.service';

import { CreateTransactionRequest } from '../transaction.interface';

@Component({
  selector: 'app-transaction-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './transaction-form.component.html',
  styleUrls: ['./transaction-form.component.scss']
})
export class TransactionFormComponent implements OnInit {

  customers: Customer[] = [];
  accounts: Account[] = [];

  saving = false;
  loading = true;
  errorMessage = '';

  transaction = {
    code: '',
    customerId: 0,
    accountId: 0,
    observations: ''
  };    

  constructor(
    private router: Router,
    private customerService: CustomerService,
    private accountService: AccountService,
    private transactionService: TransactionService
  ) {
  }

  ngOnInit(): void {
    this.loadCustomers();
    this.loadAccounts();
  }

  loadCustomers(): void {
    this.customerService.getAll().subscribe({
      next: response => {
        this.customers = response.filter(
          customer => customer.active
        );

        this.checkLoading();
      },
      error: error => {
        console.error(error);

        this.errorMessage =
          'No se pudieron cargar los clientes.';

        this.loading = false;
      }
    });
  }

  loadAccounts(): void {
    this.accountService.getAll().subscribe({
      next: response => {
        this.accounts = response.filter(
          account => account.active
        );

        this.checkLoading();
      },
      error: error => {
        console.error(error);

        this.errorMessage =
          'No se pudieron cargar las cuentas.';

        this.loading = false;
      }
    });
  }

  checkLoading(): void {
    if (
      this.customers.length >= 0 &&
      this.accounts.length >= 0
    ) {
      this.loading = false;
    }
  }

  save(form: NgForm): void {
    if (form.invalid) {
      form.control.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    const request: CreateTransactionRequest = {
      code: this.transaction.code.toUpperCase().trim(),
      customerID: Number(this.transaction.customerId),
      accountID: Number(this.transaction.accountId),      
      observations: this.transaction.observations.trim()
    };

    this.transactionService.create(request).subscribe({
      next: () => {
        this.router.navigate(['/transactions']);
      },
      error: error => {
        console.error(error);

        this.errorMessage =
          error.error?.message ??
          'No se pudo registrar la transacción.';

        this.saving = false;
      }
    });
  }
  
}