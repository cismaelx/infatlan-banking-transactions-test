import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import {
  BankTransaction,
  TransactionType
} from '../transaction.interface';

import { TransactionService } from '../transaction.service';

import { getApiErrorMessage } from '../../../core/utils/http-error.util';

type TransactionTypeFilter =
  | 'ALL'
  | TransactionType;

interface TransactionTypeOption {
  value: TransactionTypeFilter;
  label: string;
}

@Component({
  selector: 'app-transaction-history',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './transaction-history.component.html',
  styleUrl: './transaction-history.component.scss'
})
export class TransactionHistoryComponent
  implements OnInit {

  readonly transactionTypeOptions:
    ReadonlyArray<TransactionTypeOption> = [
      {
        value: 'ALL',
        label: 'Todos los movimientos'
      },
      {
        value: 'CREDIT',
        label: 'Créditos'
      },
      {
        value: 'DEBIT',
        label: 'Débitos'
      },
      {
        value: 'TRANSFER',
        label: 'Transferencias'
      }
    ];

  transactions: BankTransaction[] = [];

  search = '';
  selectedType: TransactionTypeFilter = 'ALL';

  loading = false;
  errorMessage = '';

  constructor(
    private readonly transactionService:
      TransactionService
  ) {
  }

  ngOnInit(): void {
    this.loadTransactions();
  }

  get filteredTransactions():
    BankTransaction[] {

    const normalizedSearch =
      this.search.trim().toLowerCase();

    return this.transactions.filter(transaction => {
      const matchesType =
        this.selectedType === 'ALL' ||
        transaction.transactionType ===
        this.selectedType;

      if (!matchesType)
        return false;

      if (!normalizedSearch)
        return true;

      const searchableText = [
        transaction.reference,
        transaction.sourceAccountNumber ?? '',
        transaction.destinationAccountNumber ?? '',
        transaction.description ?? '',
        transaction.performedByName
      ]
        .join(' ')
        .toLowerCase();

      return searchableText.includes(
        normalizedSearch
      );
    });
  }

  get creditCount(): number {
    return this.transactions.filter(
      transaction =>
        transaction.transactionType === 'CREDIT'
    ).length;
  }

  get debitCount(): number {
    return this.transactions.filter(
      transaction =>
        transaction.transactionType === 'DEBIT'
    ).length;
  }

  get transferCount(): number {
    return this.transactions.filter(
      transaction =>
        transaction.transactionType === 'TRANSFER'
    ).length;
  }

  loadTransactions(): void {
    this.loading = true;
    this.errorMessage = '';

    this.transactionService.getAll().subscribe({
      next: transactions => {
        this.transactions = transactions;
        this.loading = false;
      },
      error: error => {
        this.errorMessage = getApiErrorMessage(
          error,
          'No se pudieron cargar las transacciones.'
        );

        this.loading = false;
      }
    });
  }

  clearFilters(): void {
    this.search = '';
    this.selectedType = 'ALL';
  }

  getTransactionTypeLabel(
    transactionType: TransactionType
  ): string {

    switch (transactionType) {
      case 'CREDIT':
        return 'Crédito';

      case 'DEBIT':
        return 'Débito';

      case 'TRANSFER':
        return 'Transferencia';

      default:
        return transactionType;
    }
  }

  getAmountPrefix(
    transactionType: TransactionType
  ): string {

    switch (transactionType) {
      case 'CREDIT':
        return '+';

      case 'DEBIT':
        return '-';

      default:
        return '';
    }
  }

  trackByTransactionId(
    index: number,
    transaction: BankTransaction
  ): number {

    return transaction.id;
  }
}