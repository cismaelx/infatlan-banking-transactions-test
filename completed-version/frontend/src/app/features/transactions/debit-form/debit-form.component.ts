import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Account } from '../../accounts/account.interface';
import { AccountService } from '../../accounts/account.service';

import { DebitRequest } from '../transaction.interface';
import { TransactionService } from '../transaction.service';

import { getApiErrorMessage } from '../../../core/utils/http-error.util';

interface DebitFormData {
  accountId: number | null;
  amount: number | null;
  description: string;
}

@Component({
  selector: 'app-debit-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './debit-form.component.html',
  styleUrl: './debit-form.component.scss'
})
export class DebitFormComponent implements OnInit {

  accounts: Account[] = [];

  loading = true;
  saving = false;

  errorMessage = '';

  debit: DebitFormData = {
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
    if (this.debit.accountId === null)
      return undefined;

    return this.accounts.find(
      account => account.id === this.debit.accountId
    );
  }

  get resultingBalance(): number {
    const currentBalance =
      Number(this.selectedAccount?.balance ?? 0);

    const debitAmount =
      Number(this.debit.amount ?? 0);

    return currentBalance - debitAmount;
  }

  get hasInsufficientBalance(): boolean {
    if (
      !this.selectedAccount ||
      this.debit.amount === null
    ) {
      return false;
    }

    return (
      Number(this.debit.amount) >
      Number(this.selectedAccount.balance)
    );
  }

  save(form: NgForm): void {
    if (form.invalid) {
      form.control.markAllAsTouched();
      return;
    }

    if (
      this.debit.accountId === null ||
      this.debit.amount === null
    ) {
      this.errorMessage =
        'Debe seleccionar una cuenta e ingresar el monto.';

      return;
    }

    if (this.debit.amount < 0.01) {
      this.errorMessage =
        'El monto debe ser mayor o igual a 0.01.';

      return;
    }

    if (this.hasInsufficientBalance) {
      this.errorMessage =
        'El monto del débito supera el saldo disponible.';

      return;
    }

    const confirmed = confirm(
      `¿Desea debitar ${this.formatAmount(
        this.debit.amount
      )} de la cuenta ${this.selectedAccount?.accountNumber ?? ''
      }?`
    );

    if (!confirmed)
      return;

    this.saving = true;
    this.errorMessage = '';

    const request: DebitRequest = {
      accountId: this.debit.accountId,
      amount: Number(this.debit.amount),
      description: this.normalizeOptionalText(
        this.debit.description
      )
    };

    this.transactionService.debit(request).subscribe({
      next: transaction => {
        this.router.navigate([
          '/transactions',
          transaction.id
        ]);
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudo registrar el débito.'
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
          account =>
            account.active &&
            Number(account.balance) > 0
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