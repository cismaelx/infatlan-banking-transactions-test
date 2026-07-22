import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { Account } from '../account.interface';
import { AccountService } from '../account.service';

@Component({
  selector: 'app-account-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink
  ],
  templateUrl: './account-detail.component.html',
  styleUrls: ['./account-detail.component.scss']
})
export class AccountDetailComponent implements OnInit {

  account?: Account;
  loading = true;
  errorMessage = '';

  constructor(
    private activatedRoute: ActivatedRoute,
    private accountService: AccountService
  ) {
  }

  ngOnInit(): void {
    const id = Number(
      this.activatedRoute.snapshot.paramMap.get('id')
    );

    if (!id) {
      this.errorMessage = 'La cuenta no es válida.';
      this.loading = false;
      return;
    }

    this.accountService.getById(id).subscribe({
      next: response => {
        this.account = response;
        this.loading = false;
      },
      error: error => {
        console.error(error);

        this.errorMessage =
          'No se pudo cargar la cuenta.';

        this.loading = false;
      }
    });
  }
  
}