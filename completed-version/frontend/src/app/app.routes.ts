import { Routes } from '@angular/router';

import { MainLayoutComponent } from './layout/main-layout/main-layout.component';

export const routes: Routes = [
    {
        path: '',
        component: MainLayoutComponent,
        children: [
            {
                path: '',
                redirectTo: 'dashboard',
                pathMatch: 'full'
            },
            {
                path: 'dashboard',
                loadComponent: () =>
                    import(
                        './features/dashboard/dashboard/dashboard.component'
                    ).then(
                        component => component.DashboardComponent
                    )
            },
            {
                path: 'customers',
                children: [
                    {
                        path: '',
                        loadComponent: () =>
                            import(
                                './features/customers/customer-list/customer-list.component'
                            ).then(
                                component => component.CustomerListComponent
                            )
                    },
                    {
                        path: 'new',
                        loadComponent: () =>
                            import(
                                './features/customers/customer-form/customer-form.component'
                            ).then(
                                component => component.CustomerFormComponent
                            )
                    },
                    {
                        path: ':id/edit',
                        loadComponent: () =>
                            import(
                                './features/customers/customer-form/customer-form.component'
                            ).then(
                                component => component.CustomerFormComponent
                            )
                    },
                    {
                        path: ':id',
                        loadComponent: () =>
                            import(
                                './features/customers/customer-detail/customer-detail.component'
                            ).then(
                                component => component.CustomerDetailComponent
                            )
                    }
                ]
            },
            {
                path: 'accounts',
                children: [
                    {
                        path: '',
                        loadComponent: () =>
                            import(
                                './features/accounts/account-list/account-list.component'
                            ).then(
                                component => component.AccountListComponent
                            )
                    },
                    {
                        path: 'new',
                        loadComponent: () =>
                            import(
                                './features/accounts/account-form/account-form.component'
                            ).then(
                                component => component.AccountFormComponent
                            )
                    },
                    {
                        path: ':id/edit',
                        loadComponent: () =>
                            import(
                                './features/accounts/account-form/account-form.component'
                            ).then(
                                component => component.AccountFormComponent
                            )
                    },
                    {
                        path: ':id',
                        loadComponent: () =>
                            import(
                                './features/accounts/account-detail/account-detail.component'
                            ).then(
                                component => component.AccountDetailComponent
                            )
                    }
                ]
            },
            {
                path: 'transactions',
                children: [
                    {
                        path: '',
                        redirectTo: 'history',
                        pathMatch: 'full'
                    },
                    {
                        path: 'credit',
                        loadComponent: () =>
                            import(
                                './features/transactions/credit-form/credit-form.component'
                            ).then(
                                component => component.CreditFormComponent
                            )
                    },
                    {
                        path: 'debit',
                        loadComponent: () =>
                            import(
                                './features/transactions/debit-form/debit-form.component'
                            ).then(
                                component => component.DebitFormComponent
                            )
                    },
                    {
                        path: 'transfer',
                        loadComponent: () =>
                            import(
                                './features/transactions/transfer-form/transfer-form.component'
                            ).then(
                                component => component.TransferFormComponent
                            )
                    },
                    {
                        path: 'history',
                        loadComponent: () =>
                            import(
                                './features/transactions/transaction-history/transaction-history.component'
                            ).then(
                                component => component.TransactionHistoryComponent
                            )
                    },
                    {
                        path: ':id',
                        loadComponent: () =>
                            import(
                                './features/transactions/transaction-detail/transaction-detail.component'
                            ).then(
                                component => component.TransactionDetailComponent
                            )
                    }
                ]
            }
        ]
    },
    {
        path: '**',
        redirectTo: ''
    }
];