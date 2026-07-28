import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import {
  Account,
  AccountType
} from '../account.interface';

import { AccountService } from '../account.service';

import { getApiErrorMessage } from '../../../core/utils/http-error.util';

@Component({
  selector: 'app-account-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink
  ],
  templateUrl: './account-detail.component.html',
  styleUrl: './account-detail.component.scss'
})
export class AccountDetailComponent implements OnInit {

  account?: Account;

  loading = true;
  deactivating = false;

  errorMessage = '';

  constructor(
    private readonly activatedRoute: ActivatedRoute,
    private readonly accountService: AccountService
  ) {
  }

  ngOnInit(): void {
    const id = Number(
      this.activatedRoute.snapshot.paramMap.get('id')
    );

    if (!Number.isInteger(id) || id <= 0) {
      this.errorMessage =
        'El identificador de la cuenta no es válido.';

      this.loading = false;
      return;
    }

    this.loadAccount(id);
  }

  private loadAccount(id: number): void {
    this.loading = true;
    this.errorMessage = '';

    this.accountService.getById(id).subscribe({
      next: account => {
        this.account = account;
        this.loading = false;
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudo cargar la cuenta.'
        );

        this.loading = false;
      }
    });
  }

  deactivate(): void {
    if (!this.account || !this.account.active)
      return;

    if (Number(this.account.balance) > 0) {
      this.errorMessage =
        'No se puede desactivar una cuenta con saldo disponible.';

      return;
    }

    const confirmed = confirm(
      `¿Desea dar de baja la cuenta ${this.account.accountNumber}?`
    );

    if (!confirmed)
      return;

    this.deactivating = true;
    this.errorMessage = '';

    this.accountService
      .deactivate(this.account.id)
      .subscribe({
        next: () => {
          if (this.account)
            this.account.active = false;

          this.deactivating = false;
        },
        error: error => {
          this.errorMessage = getApiErrorMessage(
            error,
            'No se pudo desactivar la cuenta.'
          );

          this.deactivating = false;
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