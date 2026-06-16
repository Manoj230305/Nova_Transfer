import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AccountService, Account } from '../../services/account.service';
import { TransferService, TransferResponse } from '../../services/transfer.service';

@Component({
  selector: 'app-transfer-form',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './transfer-form.component.html',
  styleUrls: ['./transfer-form.component.css']
})
export class TransferFormComponent implements OnInit {
  accounts: Account[] = [];
  
  // Form Fields
  sourceAccountId: number | null = null;
  destinationAccountId: number | null = null;
  amount: number | null = null;
  currency = 'USD';
  idempotencyKey = '';
  
  // Operation States
  loadingAccounts = true;
  submitting = false;
  successResponse: TransferResponse | null = null;
  errorMessage = '';
  
  constructor(
    private route: ActivatedRoute,
    private accountService: AccountService,
    private transferService: TransferService
  ) {}

  ngOnInit(): void {
    this.fetchAccounts();
    this.generateIdempotencyKey();
  }

  fetchAccounts(): void {
    this.loadingAccounts = true;
    this.accountService.getAccountsForCurrentUser().subscribe({
      next: (data) => {
        this.accounts = data.filter(acc => acc.status === 'ACTIVE');
        this.loadingAccounts = false;
        
        // Handle pre-selected source account from query parameter
        this.route.queryParams.subscribe(params => {
          const preSelectedSource = params['source'];
          if (preSelectedSource) {
            const sourceId = Number(preSelectedSource);
            if (this.accounts.some(acc => acc.accountId === sourceId)) {
              this.sourceAccountId = sourceId;
              // Set corresponding currency
              const matchingAcc = this.accounts.find(acc => acc.accountId === sourceId);
              if (matchingAcc) this.currency = matchingAcc.currency;
            }
          } else if (this.accounts.length > 0) {
            this.sourceAccountId = this.accounts[0].accountId;
            this.currency = this.accounts[0].currency;
          }
        });
      },
      error: (err) => {
        this.loadingAccounts = false;
        this.errorMessage = 'Failed to load your accounts. You cannot make a transfer.';
      }
    });
  }

  onSourceAccountChange(): void {
    if (this.sourceAccountId) {
      const selected = this.accounts.find(a => a.accountId === Number(this.sourceAccountId));
      if (selected) {
        this.currency = selected.currency;
      }
    }
  }

  generateIdempotencyKey(): void {
    // Generate a RFC4122 compliant UUID v4 using crypto API
    try {
      this.idempotencyKey = window.crypto.randomUUID();
    } catch (e) {
      // Fallback generator in case crypto.randomUUID() is unavailable (e.g. non-HTTPS local runs in older browsers)
      this.idempotencyKey = 'fxxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
        const r = (Math.random() * 16) | 0;
        const v = c === 'x' ? r : (r & 0x3) | 0x8;
        return v.toString(16);
      });
    }
  }

  onSubmit(): void {
    if (!this.sourceAccountId || !this.destinationAccountId || !this.amount || !this.idempotencyKey) {
      this.errorMessage = 'Please complete all required fields.';
      return;
    }

    if (this.amount <= 0) {
      this.errorMessage = 'Transfer amount must be greater than zero.';
      return;
    }

    if (Number(this.sourceAccountId) === Number(this.destinationAccountId)) {
      this.errorMessage = 'Source and destination accounts must be different.';
      return;
    }

    this.submitting = true;
    this.errorMessage = '';
    this.successResponse = null;

    const request = {
      sourceAccountId: Number(this.sourceAccountId),
      destinationAccountId: Number(this.destinationAccountId),
      amount: Number(this.amount),
      currency: this.currency,
      idempotencyKey: this.idempotencyKey
    };

    this.transferService.createTransfer(request).subscribe({
      next: (res) => {
        this.submitting = false;
        this.successResponse = res;
        // Success: Clear the form fields but preserve response
        this.resetForm(false); // Do not generate key yet, let them view the success card.
      },
      error: (err) => {
        this.submitting = false;
        if (err.status === 409 || err.error?.message?.includes('idempotency')) {
          this.errorMessage = 'Idempotency conflict: A transfer with this key has already been processed.';
        } else {
          this.errorMessage = err.error?.message || 'Transfer failed. Please check balance and destination ID.';
        }
      }
    });
  }

  resetForm(createNewKey = true): void {
    this.destinationAccountId = null;
    this.amount = null;
    if (createNewKey) {
      this.generateIdempotencyKey();
      this.successResponse = null;
      this.errorMessage = '';
    }
  }
}
