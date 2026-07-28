import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import {
  BankTransaction,
  TransactionType
} from '../transaction.interface';

import { TransactionService } from '../transaction.service';

import { getApiErrorMessage } from '../../../core/utils/http-error.util';

@Component({
  selector: 'app-transaction-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink
  ],
  templateUrl: './transaction-detail.component.html',
  styleUrl: './transaction-detail.component.scss'
})
export class TransactionDetailComponent
  implements OnInit {

  transaction?: BankTransaction;

  loading = true;
  errorMessage = '';

  constructor(
    private readonly activatedRoute: ActivatedRoute,
    private readonly transactionService:
      TransactionService
  ) {
  }

  ngOnInit(): void {
    const idParameter =
      this.activatedRoute.snapshot.paramMap.get('id');

    const id = Number(idParameter);

    if (
      !idParameter ||
      !Number.isInteger(id) ||
      id <= 0
    ) {
      this.errorMessage =
        'El identificador de la transacción no es válido.';

      this.loading = false;
      return;
    }

    this.loadTransaction(id);
  }

  getTransactionTypeLabel(
    transactionType: TransactionType
  ): string {

    switch (transactionType) {
      case 'CREDIT':
        return 'Crédito bancario';

      case 'DEBIT':
        return 'Débito bancario';

      case 'TRANSFER':
        return 'Transferencia interna';

      default:
        return transactionType;
    }
  }

  getTransactionDescription(
    transactionType: TransactionType
  ): string {

    switch (transactionType) {
      case 'CREDIT':
        return 'Ingreso de fondos registrado en una cuenta bancaria.';

      case 'DEBIT':
        return 'Salida de fondos registrada desde una cuenta bancaria.';

      case 'TRANSFER':
        return 'Movimiento de fondos realizado entre dos cuentas bancarias.';

      default:
        return 'Movimiento bancario registrado.';
    }
  }

  getTransactionIcon(
    transactionType: TransactionType
  ): string {

    switch (transactionType) {
      case 'CREDIT':
        return '+';

      case 'DEBIT':
        return '−';

      case 'TRANSFER':
        return '⇄';

      default:
        return '•';
    }
  }

  getAmountPrefix(
    transactionType: TransactionType
  ): string {

    switch (transactionType) {
      case 'CREDIT':
        return '+';

      case 'DEBIT':
        return '−';

      default:
        return '';
    }
  }

  getNewOperationRoute(
    transactionType: TransactionType
  ): string {

    switch (transactionType) {
      case 'CREDIT':
        return '/transactions/credit';

      case 'DEBIT':
        return '/transactions/debit';

      case 'TRANSFER':
        return '/transactions/transfer';

      default:
        return '/transactions/history';
    }
  }

  getNewOperationLabel(
    transactionType: TransactionType
  ): string {

    switch (transactionType) {
      case 'CREDIT':
        return 'Registrar otro crédito';

      case 'DEBIT':
        return 'Registrar otro débito';

      case 'TRANSFER':
        return 'Realizar otra transferencia';

      default:
        return 'Nueva operación';
    }
  }

  private loadTransaction(id: number): void {
    this.loading = true;
    this.errorMessage = '';

    this.transactionService
      .getById(id)
      .subscribe({
        next: transaction => {
          this.transaction = transaction;
          this.loading = false;
        },
        error: error => {
          this.errorMessage = getApiErrorMessage(
            error,
            'No se pudo cargar la transacción.'
          );

          this.loading = false;
        }
      });
  }
}