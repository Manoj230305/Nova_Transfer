import { Component, computed, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { RewardService } from '../../services/reward.service';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './layout.component.html',
  styleUrls: ['./layout.component.css']
})
export class LayoutComponent implements OnInit {
  // Use signal computed properties for reactivity
  username = computed(() => this.authService.currentUser()?.username || 'Guest');
  rewardPoints = signal<number | null>(null);
  
  constructor(
    private authService: AuthService,
    private rewardService: RewardService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.fetchRewardPoints();
  }

  fetchRewardPoints(): void {
    if (this.authService.isLoggedIn()) {
      this.rewardService.getRewardSummary().subscribe({
        next: (data) => {
          this.rewardPoints.set(data.totalPoints);
        },
        error: (err) => {
          console.error('Error fetching layout reward points', err);
        }
      });
    }
  }

  onLogout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
