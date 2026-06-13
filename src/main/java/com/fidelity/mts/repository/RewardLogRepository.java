package com.fidelity.mts.repository;

import com.fidelity.mts.entity.RewardLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RewardLogRepository extends JpaRepository<RewardLog, Long> {

    // Using Java class name and property names
    @Query("SELECT COALESCE(SUM(r.pointsEarned), 0) FROM RewardLog r WHERE r.accountId = :accountId")
    Integer getTotalRewardPointsByAccountId(@Param("accountId") Long accountId);

    // NEW: Fetch all reward logs for a user, newest first
    List<RewardLog> findByAccountIdOrderByCreatedOnDesc(Long accountId);
}