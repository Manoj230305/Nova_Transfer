import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Transaction } from './transaction.service';

export interface RewardResponse {
  totalPoints: number;
  rewardHistory: Transaction[];
}

@Injectable({
  providedIn: 'root'
})
export class RewardService {
  private apiUrl = 'http://localhost:8080/api/rewards';

  constructor(private http: HttpClient) {}

  getRewardSummary(): Observable<RewardResponse> {
    return this.http.get<RewardResponse>(this.apiUrl);
  }
}
