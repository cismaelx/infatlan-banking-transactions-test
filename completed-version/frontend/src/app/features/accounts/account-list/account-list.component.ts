import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Account } from '../account.interface';
import { AccountService } from '../account.service';

@Component({
  selector: 'app-account-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './account-list.component.html',
  styleUrls: ['./account-list.component.scss']
})
export class AccountListComponent implements OnInit {

  accounts: Account[] = [];
  search = '';
  loading = false;
  errorMessage = '';

  constructor(
    private accountService: AccountService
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


    return this.accounts.filter(account =>
      account.code.toLowerCase().includes(normalizedSearch) ||
      account.name.toLowerCase().includes(normalizedSearch)
    );
  }

  loadAccounts(): void {
    this.loading = true;
    this.errorMessage = '';

    this.accountService.getAll().subscribe({
      next: response => {
        this.accounts = response;
        this.loading = false;
      },
      error: error => {
        console.error(error);

        this.errorMessage =
          'No se pudieron cargar las cuentas.';

        this.loading = false;
      }
    });
  }

  clearSearch(): void {
    this.search = '';
  }
  
}