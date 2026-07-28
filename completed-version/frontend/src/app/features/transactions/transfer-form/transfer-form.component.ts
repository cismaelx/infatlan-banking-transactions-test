import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Account } from '../../accounts/account.interface';
import { AccountService } from '../../accounts/account.service';

import { TransferRequest } from '../transaction.interface';
import { TransactionService } from '../transaction.service';

import { getApiErrorMessage } from '../../../core/utils/http-error.util';

interface TransferFormData {
  sourceAccountId: number | null;
  destinationAccountId: number | null;
  amount: number | null;
  description: string;
}

@Component({
  selector: 'app-transfer-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './transfer-form.component.html',
  styleUrl: './transfer-form.component.scss'
})
export class TransferFormComponent implements OnInit {

  accounts: Account[] = [];

  loading = true;
  saving = false;

  errorMessage = '';

  transfer: TransferFormData = {
    sourceAccountId: null,
    destinationAccountId: null,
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

  get sourceAccounts(): Account[] {
    return this.accounts.filter(
      account =>
        account.active &&
        Number(account.balance) > 0
    );
  }

  get destinationAccounts(): Account[] {
    return this.accounts.filter(
      account =>
        account.active &&
        account.id !== this.transfer.sourceAccountId
    );
  }

  get selectedSourceAccount(): Account | undefined {
    if (this.transfer.sourceAccountId === null)
      return undefined;

    return this.accounts.find(
      account =>
        account.id === this.transfer.sourceAccountId
    );
  }

  get selectedDestinationAccount(): Account | undefined {
    if (this.transfer.destinationAccountId === null)
      return undefined;

    return this.accounts.find(
      account =>
        account.id === this.transfer.destinationAccountId
    );
  }

  get sourceBalanceAfter(): number {
    const currentBalance =
      Number(this.selectedSourceAccount?.balance ?? 0);

    const amount =
      Number(this.transfer.amount ?? 0);

    return currentBalance - amount;
  }

  get destinationBalanceAfter(): number {
    const currentBalance =
      Number(this.selectedDestinationAccount?.balance ?? 0);

    const amount =
      Number(this.transfer.amount ?? 0);

    return currentBalance + amount;
  }

  get hasInsufficientBalance(): boolean {
    if (
      !this.selectedSourceAccount ||
      this.transfer.amount === null
    ) {
      return false;
    }

    return (
      Number(this.transfer.amount) >
      Number(this.selectedSourceAccount.balance)
    );
  }

  get hasSameAccount(): boolean {
    return (
      this.transfer.sourceAccountId !== null &&
      this.transfer.sourceAccountId ===
      this.transfer.destinationAccountId
    );
  }

  selectSourceAccount(
    accountId: number | null
  ): void {

    this.transfer.sourceAccountId = accountId;

    if (
      accountId !== null &&
      accountId === this.transfer.destinationAccountId
    ) {
      this.transfer.destinationAccountId = null;
    }
  }

  selectDestinationAccount(
    accountId: number | null
  ): void {

    this.transfer.destinationAccountId = accountId;
  }

  save(form: NgForm): void {
    if (form.invalid) {
      form.control.markAllAsTouched();
      return;
    }

    if (
      this.transfer.sourceAccountId === null ||
      this.transfer.destinationAccountId === null ||
      this.transfer.amount === null
    ) {
      this.errorMessage =
        'Debe seleccionar ambas cuentas e ingresar el monto.';

      return;
    }

    if (this.hasSameAccount) {
      this.errorMessage =
        'Las cuentas de origen y destino deben ser diferentes.';

      return;
    }

    if (this.transfer.amount < 0.01) {
      this.errorMessage =
        'El monto debe ser mayor o igual a 0.01.';

      return;
    }

    if (this.hasInsufficientBalance) {
      this.errorMessage =
        'El monto supera el saldo disponible de la cuenta de origen.';

      return;
    }

    const confirmed = confirm(
      `¿Desea transferir ${this.formatAmount(
        this.transfer.amount
      )} de la cuenta ${this.selectedSourceAccount?.accountNumber ?? ''
      } hacia la cuenta ${this.selectedDestinationAccount?.accountNumber ?? ''
      }?`
    );

    if (!confirmed)
      return;

    this.saving = true;
    this.errorMessage = '';

    const request: TransferRequest = {
      sourceAccountId:
        this.transfer.sourceAccountId,

      destinationAccountId:
        this.transfer.destinationAccountId,

      amount:
        Number(this.transfer.amount),

      description:
        this.normalizeOptionalText(
          this.transfer.description
        )
    };

    this.transactionService
      .transfer(request)
      .subscribe({
        next: transaction => {
          this.router.navigate([
            '/transactions',
            transaction.id
          ]);
        },
        error: error => {
          this.errorMessage = getApiErrorMessage(
            error,
            'No se pudo realizar la transferencia.'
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
          this.selectedSourceAccount
            ?.accountCurrency ?? 'HNL',

        minimumFractionDigits: 2
      }
    ).format(amount);
  }
}