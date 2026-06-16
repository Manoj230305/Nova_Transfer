import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Transaction {
  transactionId: number;
  sourceAccountId: number;
  destinationAccountId: number;
  amount: number;
  currency: string;
  type: 'TRANSFER' | 'DEBIT' | 'CREDIT';
  status: 'PENDING' | 'COMPLETED' | 'FAILED' | 'REVERSED';
  reference: string;
  timestamp: string;
  rewardPoints?: number;
  description?: string;
}

export interface SpringPage<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class TransactionService {
  private apiUrl = 'http://localhost:8080/api/transactions';

  constructor(private http: HttpClient) {}

  getTransactionHistory(accountId: number, page: number = 0, size: number = 20): Observable<SpringPage<Transaction>> {
    const params = new HttpParams()
      .set('accountId', accountId.toString())
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<SpringPage<Transaction>>(this.apiUrl, { params });
  }
}
