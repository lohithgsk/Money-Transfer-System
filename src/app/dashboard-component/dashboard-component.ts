import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth-service';
import { AccountService } from '../account-service';
import { ChangeDetectorRef } from '@angular/core';

import { PLATFORM_ID, Inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';

@Component({
  selector: 'app-dashboard',
  standalone: false,
  templateUrl: './dashboard-component.html',
  styleUrls: ['./dashboard-component.css']
})
export class DashboardComponent implements OnInit {
  user: any;
  balance: number = 0;
  rewardBalance: number = 0;

  constructor(
    private authService: AuthService,
    private accountService: AccountService,
    private cdRef: ChangeDetectorRef,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {}

  ngOnInit(): void {
    if (isPlatformBrowser(this.platformId)) {
      this.user = this.authService.getCurrentUser();
      if (this.user) {
        this.refreshBalance();
        
        // Fetch Rewards
        this.accountService.getRewardBalance(this.user.id).subscribe({
          next: (points) => {
            this.rewardBalance = points;
            this.cdRef.detectChanges(); // <--- FIX 1: Ensure UI updates immediately
          },
          error: (err) => {
            console.error('Failed to fetch reward balance', err);
          }
        });
      }  
    }
  }

  refreshBalance() {
    this.accountService.getBalance(this.user.id).subscribe({
      next: (data) => {
        this.balance = typeof data === 'number' ? data : Number(data);
        
        // <--- FIX 2: Update local storage so other pages see the fresh balance
        this.user.balance = this.balance;
        if (typeof window !== 'undefined' && window.localStorage) {
           localStorage.setItem('currentUser', JSON.stringify(this.user));
        }

        this.cdRef.detectChanges();
        console.log('Balance loaded:', this.balance);
      },
      error: (err) => {
        console.error('Error loading balance:', err);
        this.balance = 0;
      }
    });
  }

  logout() {
    this.authService.logout();
  }
}