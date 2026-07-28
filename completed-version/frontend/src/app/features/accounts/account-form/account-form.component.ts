import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import {
  AccountType,
  CreateAccountRequest,
  UpdateAccountRequest
} from '../account.interface';

import { AccountService } from '../account.service';

import { Customer } from '../../customers/customer.interface';
import { CustomerService } from '../../customers/customer.service';

import { getApiErrorMessage } from '../../../core/utils/http-error.util';

interface AccountFormData {
  accountNumber: string;
  customerId: number | null;
  accountType: AccountType | '';
  description: string;
}

interface AccountTypeOption {
  value: AccountType;
  label: string;
}

@Component({
  selector: 'app-account-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './account-form.component.html',
  styleUrl: './account-form.component.scss'
})
export class AccountFormComponent implements OnInit {

  readonly accountTypes:
    ReadonlyArray<AccountTypeOption> = [
      {
        value: 'SAVINGS',
        label: 'Cuenta de ahorro'
      },
      {
        value: 'CHECKING',
        label: 'Cuenta de cheques'
      }
    ];

  activeCustomers: Customer[] = [];

  accountId: number | null = null;

  isEditMode = false;
  loading = false;
  saving = false;

  errorMessage = '';

  customerCode = '';
  customerFullName = '';

  account: AccountFormData = {
    accountNumber: '',
    customerId: null,
    accountType: '',
    description: ''
  };

  constructor(
    private readonly activatedRoute: ActivatedRoute,
    private readonly router: Router,
    private readonly accountService: AccountService,
    private readonly customerService: CustomerService
  ) {
  }

  ngOnInit(): void {
    const idParameter =
      this.activatedRoute.snapshot.paramMap.get('id');

    if (!idParameter) {
      this.loadActiveCustomers();
      return;
    }

    const id = Number(idParameter);

    if (!Number.isInteger(id) || id <= 0) {
      this.errorMessage =
        'El identificador de la cuenta no es válido.';

      return;
    }

    this.accountId = id;
    this.isEditMode = true;

    this.loadAccount();
  }

  private loadActiveCustomers(): void {
    this.loading = true;
    this.errorMessage = '';

    this.customerService.getActive().subscribe({
      next: customers => {
        this.activeCustomers = customers;
        this.loading = false;
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudieron cargar los clientes activos.'
        );

        this.loading = false;
      }
    });
  }

  private loadAccount(): void {
    if (this.accountId === null)
      return;

    this.loading = true;
    this.errorMessage = '';

    this.accountService
      .getById(this.accountId)
      .subscribe({
        next: account => {
          this.account = {
            accountNumber:
              account.accountNumber,

            customerId:
              account.customerId,

            accountType:
              account.accountType,

            description:
              account.description ?? ''
          };

          this.customerCode =
            account.customerCode;

          this.customerFullName =
            account.customerFullName;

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

  save(form: NgForm): void {
    if (form.invalid) {
      form.control.markAllAsTouched();
      return;
    }

    if (!this.account.accountType) {
      this.errorMessage =
        'Debe seleccionar un tipo de cuenta.';

      return;
    }

    this.saving = true;
    this.errorMessage = '';

    if (this.isEditMode)
      this.updateAccount();
    else
      this.createAccount();
  }

  private createAccount(): void {
    if (
      this.account.customerId === null ||
      !this.account.accountType
    ) {
      this.saving = false;
      return;
    }

    const request: CreateAccountRequest = {
      accountNumber:
        this.account.accountNumber.trim(),

      customerId:
        this.account.customerId,

      accountType:
        this.account.accountType,

      description:
        this.normalizeOptionalText(
          this.account.description
        )
    };

    this.accountService.create(request).subscribe({
      next: account => {
        this.router.navigate([
          '/accounts',
          account.id
        ]);
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudo crear la cuenta.'
        );

        this.saving = false;
      }
    });
  }

  private updateAccount(): void {
    if (
      this.accountId === null ||
      !this.account.accountType
    ) {
      this.saving = false;
      return;
    }

    const request: UpdateAccountRequest = {
      accountType:
        this.account.accountType,

      description:
        this.normalizeOptionalText(
          this.account.description
        )
    };

    this.accountService
      .update(this.accountId, request)
      .subscribe({
        next: account => {
          this.router.navigate([
            '/accounts',
            account.id
          ]);
        },
        error: error => {
          this.errorMessage = getApiErrorMessage(
            error,
            'No se pudo actualizar la cuenta.'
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