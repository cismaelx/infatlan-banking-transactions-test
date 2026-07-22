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
                        loadComponent: () =>
                            import(
                                './features/transactions/transaction-list/transaction-list.component'
                            ).then(
                                component => component.TransactionListComponent
                            )
                    },
                    {
                        path: 'new',
                        loadComponent: () =>
                            import(
                                './features/transactions/transaction-form/transaction-form.component'
                            ).then(
                                component => component.TransactionFormComponent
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