import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { Transaction, TransactionStatus } from '../transaction.interface';
import { TransactionService } from '../transaction.service';

@Component({
  selector: 'app-transaction-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink
  ],
  templateUrl: './transaction-detail.component.html',
  styleUrls: ['./transaction-detail.component.scss']
})
export class TransactionDetailComponent implements OnInit {

  transaction?: Transaction;
  loading = true;
  errorMessage = '';

  constructor(
    private activatedRoute: ActivatedRoute,
    private transactionService: TransactionService
  ) {
  }

  ngOnInit(): void {
    const id = Number(
      this.activatedRoute.snapshot.paramMap.get('id')
    );

    if (!id) {
      this.errorMessage =
        'La transacción no es válida.';

      this.loading = false;
      return;
    }

    this.transactionService.getById(id).subscribe({
      next: response => {
        this.transaction = response;
        this.loading = false;
      },
      error: error => {
        console.error(error);

        this.errorMessage =
          'No se pudo cargar la transacción.';

        this.loading = false;
      }
    });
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