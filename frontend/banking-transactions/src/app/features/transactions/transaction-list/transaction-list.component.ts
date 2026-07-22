import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import {
  Transaction,
  TransactionStatus
} from '../transaction.interface';

import { TransactionService } from '../transaction.service';

@Component({
  selector: 'app-transaction-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './transaction-list.component.html',
  styleUrls: ['./transaction-list.component.scss']
})
export class TransactionListComponent implements OnInit {

  transactions: Transaction[] = [];
  search = '';
  loading = false;
  errorMessage = '';

  constructor(
    private transactionService: TransactionService
  ) {
  }

  ngOnInit(): void {
    this.loadTransactions();
  }

  get filteredTransactions(): Transaction[] {
    const normalizedSearch =
      this.search.trim().toLowerCase();

    if (!normalizedSearch) {
      return this.transactions;
    }

    return this.transactions.filter(transaction =>
      transaction.code
        .toLowerCase()
        .includes(normalizedSearch) ||

      transaction.customerFullName
        .toLowerCase()
        .includes(normalizedSearch) ||

      transaction.customerCode
        .toLowerCase()
        .includes(normalizedSearch) ||

      transaction.accountName
        .toLowerCase()
        .includes(normalizedSearch) ||

      transaction.accountCode
        .toLowerCase()
        .includes(normalizedSearch)
    );
  }

  loadTransactions(): void {
    this.loading = true;
    this.errorMessage = '';

    this.transactionService.getAll().subscribe({
      next: response => {
        this.transactions = response;
        this.loading = false;
      },
      error: error => {
        console.error(error);

        this.errorMessage =
          'No se pudieron cargar las transacciones.';

        this.loading = false;
      }
    });
  }

  approve(transaction: Transaction): void {
    const confirmed = confirm(
      `¿Desea aprobar la transacción ${transaction.code}?`
    );

    if (!confirmed)
      return;

    this.transactionService
      .approve(transaction.id)
      .subscribe({
        next: () => {
          this.loadTransactions();
        },
        error: error => {
          console.error(error);
          alert('No se pudo aprobar la transacción.');
        }
      });
  }

  reject(transaction: Transaction): void {
    const reason = prompt(
      `Ingrese el motivo de rechazo para ${transaction.code}:`
    );

    if (reason === null)
      return;

    if (!reason.trim()) {
      alert('Debe ingresar un motivo de rechazo.');
      return;
    }

    this.transactionService
      .reject(transaction.id, reason.trim())
      .subscribe({
        next: () => {
          this.loadTransactions();
        },
        error: error => {
          console.error(error);
          alert('No se pudo rechazar la transacción.');
        }
      });
  }

  clearSearch(): void {
    this.search = '';
  }

  getStatusName(status: TransactionStatus): string {
    switch (status) {
      case 'PENDING':
        return 'Pendiente';

      case 'APPROVED':
        return 'Aprobada';

      case 'REJECTED':
        return 'Rechazada';

      default:
        return status;
    }
  }
}