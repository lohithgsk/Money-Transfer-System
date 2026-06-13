package com.fidelity.mts.service;

import com.fidelity.mts.entity.RewardLog;
import com.fidelity.mts.entity.TransactionLog;
import com.fidelity.mts.enums.TransactionStatus;
import com.fidelity.mts.repository.RewardLogRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class RewardService {

    private final RewardLogRepository rewardLogRepository;
    private static final BigDecimal ELIGIBLE_AMOUNT_THRESHOLD = new BigDecimal("100");

    public RewardService(RewardLogRepository rewardLogRepository) {
        this.rewardLogRepository = rewardLogRepository;
    }

    public int calculateAndGrantReward(TransactionLog transaction) {
        // 1. Status is SUCCESS
        if (transaction.getStatus() != TransactionStatus.SUCCESS) return 0;

        // 2. Amount > Rs 100
        if (transaction.getAmount().compareTo(ELIGIBLE_AMOUNT_THRESHOLD) <= 0) return 0;

        // 3 & 4. Sender and receiver are different (Not a self-transfer)
        if (transaction.getFromAccountId().equals(transaction.getToAccountId())) return 0;

        // Calculation: 1 point per 100 transferred (Rounded down)
        int points = transaction.getAmount().divideToIntegralValue(ELIGIBLE_AMOUNT_THRESHOLD).intValue();

        if (points > 0) {
            RewardLog reward = new RewardLog();
            reward.setTransactionId(transaction.getId());
            reward.setAccountId(transaction.getFromAccountId()); // Incentivizing the sender
            reward.setPointsEarned(points);
            rewardLogRepository.save(reward);
        }

        return points;
    }
}