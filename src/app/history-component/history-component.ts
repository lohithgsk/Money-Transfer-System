import { Component, OnInit, ChangeDetectorRef } from '@angular/core'; 
import { AuthService } from '../auth-service';
import { AccountService } from '../account-service';

@Component({
  selector: 'app-history',
  templateUrl: './history-component.html',
  standalone: false,
  styleUrls: ['./history-component.css']
})
export class HistoryComponent implements OnInit {
  transactions: any[] = [];
  rewardLogs: any[] = []; // Track reward history separately
  filteredTransactions: any[] = []; 
  currentUser: any;
  isLoading = false;
  error: string | null = null;
  activeFilter: 'ALL' | 'SENT' | 'RECEIVED' | 'REWARDS' = 'ALL'; // Added REWARDS

  constructor(
    private authService: AuthService,
    private accountService: AccountService,
    private cdRef: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    let fallbackId = null;
    if (typeof window !== 'undefined' && typeof window.localStorage !== 'undefined') {
      fallbackId = localStorage.getItem('activeAccountId');
    }

    this.currentUser = this.authService.getCurrentUser() || (fallbackId ? { id: fallbackId } : null);

    if (this.currentUser?.id) {
      this.loadHistory();
    } else {
      this.error = 'No active user found. Please log in.';
    }
  }

  loadHistory() {
    this.isLoading = true;
    
    // 1. Fetch Standard Transactions
    this.accountService.getTransactions(this.currentUser.id).subscribe({
      next: (data) => {
        if (data && Array.isArray(data)) {
          this.transactions = data.map(tx => ({
            ...tx,
            type: (tx.fromAccountId === this.currentUser.id) ? 'DEBIT' : 'CREDIT',
            isReward: false // Explicit flag
          }));
          this.applyFilter('ALL'); 
        }
        this.isLoading = false;
        this.cdRef.detectChanges();
      },
      error: () => {
        this.error = 'Failed to load transaction history';
        this.isLoading = false;
        this.cdRef.detectChanges();
      }
    });

    // 2. Fetch Reward History
    this.accountService.getRewardHistory(this.currentUser.id).subscribe({
      next: (data) => {
        if (data && Array.isArray(data)) {
          this.rewardLogs = data.map(reward => ({
            ...reward,
            type: 'REWARD',
            isReward: true // Tag it as a reward log so HTML knows how to render it
          }));
        }
      },
      error: (err) => console.error('Failed to load reward history', err)
    });
  }

  applyFilter(type: 'ALL' | 'SENT' | 'RECEIVED' | 'REWARDS') {
    this.activeFilter = type;
    if (type === 'ALL') {
      this.filteredTransactions = this.transactions;
    } else if (type === 'SENT') {
      this.filteredTransactions = this.transactions.filter(tx => tx.type === 'DEBIT');
    } else if (type === 'RECEIVED') {
      this.filteredTransactions = this.transactions.filter(tx => tx.type === 'CREDIT');
    } else if (type === 'REWARDS') {
      this.filteredTransactions = this.rewardLogs; // Switch the list entirely to rewards
    }
  }
}