import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { RewardService, RewardResponse } from '../../services/reward.service';

@Component({
  selector: 'app-rewards',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './rewards.component.html',
  styleUrls: ['./rewards.component.css']
})
export class RewardsComponent implements OnInit {
  rewardSummary: RewardResponse | null = null;
  loading = true;
  errorMessage = '';

  constructor(private rewardService: RewardService) {}

  ngOnInit(): void {
    this.fetchRewards();
  }

  fetchRewards(): void {
    this.loading = true;
    this.errorMessage = '';
    this.rewardService.getRewardSummary().subscribe({
      next: (data) => {
        this.rewardSummary = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Error fetching rewards', err);
        this.errorMessage = 'Failed to load rewards. Please try again.';
        this.loading = false;
      }
    });
  }
}
