import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TransferRequest {
  sourceAccountId: number;
  destinationAccountId: number;
  amount: number;
  currency: string;
  idempotencyKey: string;
}

export interface TransferResponse {
  transactionId: number;
  sourceAccountId: number;
  destinationAccountId: number;
  amount: number;
  currency: string;
  status: string;
  reference: string;
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class TransferService {
  private apiUrl = 'http://localhost:8080/api/transfers';

  constructor(private http: HttpClient) {}

  createTransfer(request: TransferRequest): Observable<TransferResponse> {
    return this.http.post<TransferResponse>(this.apiUrl, request);
  }
}
