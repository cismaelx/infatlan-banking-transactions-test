import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Account } from '../../accounts/account.interface';
import { AccountService } from '../../accounts/account.service';

import { CreditRequest } from '../transaction.interface';
import { TransactionService } from '../transaction.service';

import { getApiErrorMessage } from '../../../core/utils/http-error.util';

interface CreditFormData {
  accountId: number | null;
  amount: number | null;
  description: string;
}

@Component({
  selector: 'app-credit-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './credit-form.component.html',
  styleUrl: './credit-form.component.scss'
})
export class CreditFormComponent implements OnInit {

  accounts: Account[] = [];

  loading = true;
  saving = false;

  errorMessage = '';

  credit: CreditFormData = {
    accountId: null,
    amount: null,
    description: ''
  };

  constructor(
    private readonly router: Router,
    private readonly accountService: AccountService,
    private readonly transactionService: TransactionService
  ) {
  }

  ngOnInit(): void {
    this.loadAccounts();
  }

  get selectedAccount(): Account | undefined {
    if (this.credit.accountId === null)
      return undefined;

    return this.accounts.find(
      account => account.id === this.credit.accountId
    );
  }

  get resultingBalance(): number {
    const currentBalance =
      Number(this.selectedAccount?.balance ?? 0);

    const creditAmount =
      Number(this.credit.amount ?? 0);

    return currentBalance + creditAmount;
  }

  save(form: NgForm): void {
    if (form.invalid) {
      form.control.markAllAsTouched();
      return;
    }

    if (
      this.credit.accountId === null ||
      this.credit.amount === null
    ) {
      this.errorMessage =
        'Debe seleccionar una cuenta e ingresar el monto.';

      return;
    }

    if (this.credit.amount < 0.01) {
      this.errorMessage =
        'El monto debe ser mayor o igual a 0.01.';

      return;
    }

    const confirmed = confirm(
      `¿Desea acreditar ${this.formatAmount(
        this.credit.amount
      )} a la cuenta ${this.selectedAccount?.accountNumber ?? ''
      }?`
    );

    if (!confirmed)
      return;

    this.saving = true;
    this.errorMessage = '';

    const request: CreditRequest = {
      accountId: this.credit.accountId,
      amount: Number(this.credit.amount),
      description: this.normalizeOptionalText(
        this.credit.description
      )
    };

    this.transactionService.credit(request).subscribe({
      next: transaction => {
        this.router.navigate([
          '/transactions',
          transaction.id
        ]);
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudo registrar el crédito.'
        );

        this.saving = false;
      }
    });
  }

  private loadAccounts(): void {
    this.loading = true;
    this.errorMessage = '';

    this.accountService.getAll().subscribe({
      next: accounts => {
        this.accounts = accounts.filter(
          account => account.active
        );

        this.loading = false;
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudieron cargar las cuentas bancarias.'
        );

        this.loading = false;
      }
    });
  }

  private normalizeOptionalText(
    value: string
  ): string | null {

    const normalizedValue = value.trim();

    return normalizedValue || null;
  }

  private formatAmount(amount: number): string {
    return new Intl.NumberFormat(
      'es-HN',
      {
        style: 'currency',
        currency:
          this.selectedAccount?.accountCurrency ?? 'HNL',
        minimumFractionDigits: 2
      }
    ).format(amount);
  }
}