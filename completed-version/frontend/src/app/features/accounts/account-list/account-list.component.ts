import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import {
  Account,
  AccountType
} from '../account.interface';

import { AccountService } from '../account.service';

import { getApiErrorMessage } from '../../../core/utils/http-error.util';

@Component({
  selector: 'app-account-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './account-list.component.html',
  styleUrl: './account-list.component.scss'
})
export class AccountListComponent implements OnInit {

  accounts: Account[] = [];

  search = '';
  loading = false;
  errorMessage = '';

  deactivatingAccountId: number | null = null;

  constructor(
    private readonly accountService: AccountService
  ) {
  }

  ngOnInit(): void {
    this.loadAccounts();
  }

  get filteredAccounts(): Account[] {
    const normalizedSearch =
      this.search.trim().toLowerCase();

    if (!normalizedSearch)
      return this.accounts;

    return this.accounts.filter(account => {
      const description =
        account.description?.toLowerCase() ?? '';

      const accountType =
        this.getAccountTypeLabel(
          account.accountType
        ).toLowerCase();

      return (
        account.accountNumber
          .toLowerCase()
          .includes(normalizedSearch) ||

        account.customerCode
          .toLowerCase()
          .includes(normalizedSearch) ||

        account.customerFullName
          .toLowerCase()
          .includes(normalizedSearch) ||

        accountType.includes(normalizedSearch) ||

        description.includes(normalizedSearch)
      );
    });
  }

  loadAccounts(): void {
    this.loading = true;
    this.errorMessage = '';

    this.accountService.getAll().subscribe({
      next: accounts => {
        this.accounts = accounts;
        this.loading = false;
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudieron cargar las cuentas.'
        );

        this.loading = false;
      }
    });
  }

  clearSearch(): void {
    this.search = '';
  }

  deactivate(account: Account): void {
    if (!account.active)
      return;

    if (Number(account.balance) > 0) {
      this.errorMessage =
        'No se puede desactivar una cuenta con saldo disponible.';

      return;
    }

    const confirmed = confirm(
      `¿Desea dar de baja la cuenta ${account.accountNumber}?`
    );

    if (!confirmed)
      return;

    this.errorMessage = '';
    this.deactivatingAccountId = account.id;

    this.accountService
      .deactivate(account.id)
      .subscribe({
        next: () => {
          account.active = false;
          this.deactivatingAccountId = null;
        },
        error: error => {
          this.errorMessage = getApiErrorMessage(
            error,
            'No se pudo desactivar la cuenta.'
          );

          this.deactivatingAccountId = null;
        }
      });
  }

  getAccountTypeLabel(
    accountType: AccountType
  ): string {

    switch (accountType) {
      case 'SAVINGS':
        return 'Cuenta de ahorro';

      case 'CHECKING':
        return 'Cuenta de cheques';

      default:
        return accountType;
    }
  }
}