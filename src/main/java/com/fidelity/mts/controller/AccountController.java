package com.fidelity.mts.controller;


import com.fidelity.mts.dto.AccountResponse;
import com.fidelity.mts.dto.TransactionResponse;
import com.fidelity.mts.entity.RewardLog;
import com.fidelity.mts.service.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fidelity.mts.repository.RewardLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@CrossOrigin(origins = "*")
public class AccountController {
    
    private static final Logger log = LoggerFactory.getLogger(AccountController.class);
    
    private final AccountService accountService;

    private final RewardLogRepository rewardLogRepository;
    
    @Autowired
    public AccountController(AccountService accountService, RewardLogRepository rewardLogRepository) {
        this.accountService = accountService;
        this.rewardLogRepository = rewardLogRepository;
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id) {
        log.info("Fetching account with ID: {}", id);
        
        AccountResponse account = accountService.getAccount(id);
        
        return ResponseEntity.ok(account);
    }
    
    @GetMapping("/{id}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable Long id) {
        log.info("Fetching balance for account ID: {}", id);
        
        BigDecimal balance = accountService.getBalance(id);
        
        return ResponseEntity.ok(balance);
    }
    
    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(@PathVariable Long id) {
        log.info("Fetching transactions for account ID: {}", id);
        
        List<TransactionResponse> transactions = accountService.getTransactions(id);
        
        return ResponseEntity.ok(transactions);
    }

    // NEW ENDPOINT
    @GetMapping("/{accountId}/rewards")
    public ResponseEntity<Integer> getRewardBalance(@PathVariable Long accountId) {
        Integer totalPoints = rewardLogRepository.getTotalRewardPointsByAccountId(accountId);
        return ResponseEntity.ok(totalPoints);
    }

    @GetMapping("/{accountId}/rewards/history")
    public ResponseEntity<List<RewardLog>> getRewardHistory(@PathVariable Long accountId) {
        List<RewardLog> history = rewardLogRepository.findByAccountIdOrderByCreatedOnDesc(accountId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Account API is running");
    }
}