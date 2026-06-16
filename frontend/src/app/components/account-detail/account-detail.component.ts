import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AccountService, Account } from '../../services/account.service';
import { TransactionService, Transaction, SpringPage } from '../../services/transaction.service';

@Component({
  selector: 'app-account-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './account-detail.component.html',
  styleUrls: ['./account-detail.component.css']
})
export class AccountDetailComponent implements OnInit {
  accountId!: number;
  account: Account | null = null;
  transactionsPage: SpringPage<Transaction> | null = null;
  
  loadingAccount = true;
  loadingTransactions = true;
  errorMessage = '';
  
  // Pagination
  currentPage = 0;
  pageSize = 10;

  constructor(
    private route: ActivatedRoute,
    private accountService: AccountService,
    private transactionService: TransactionService
  ) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const idStr = params.get('id');
      if (idStr) {
        this.accountId = Number(idStr);
        this.fetchAccountDetails();
        this.fetchTransactionHistory(0);
      }
    });
  }

  fetchAccountDetails(): void {
    this.loadingAccount = true;
    this.accountService.getAccountById(this.accountId).subscribe({
      next: (data) => {
        this.account = data;
        this.loadingAccount = false;
      },
      error: (err) => {
        this.loadingAccount = false;
        this.errorMessage = err.error?.message || 'Failed to load account metadata.';
      }
    });
  }

  fetchTransactionHistory(page: number): void {
    this.loadingTransactions = true;
    this.currentPage = page;
    
    this.transactionService.getTransactionHistory(this.accountId, page, this.pageSize).subscribe({
      next: (data) => {
        this.transactionsPage = data;
        this.loadingTransactions = false;
      },
      error: (err) => {
        this.loadingTransactions = false;
        this.errorMessage = err.error?.message || 'Failed to load transaction history.';
      }
    });
  }

  goToPage(page: number): void {
    if (this.transactionsPage && page >= 0 && page < this.transactionsPage.totalPages) {
      this.fetchTransactionHistory(page);
    }
  }
}
