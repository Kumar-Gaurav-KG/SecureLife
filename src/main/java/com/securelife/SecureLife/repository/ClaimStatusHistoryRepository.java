package com.securelife.SecureLife.repository;

import com.securelife.SecureLife.entity.ClaimStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimStatusHistoryRepository extends JpaRepository<ClaimStatusHistory, Long> {

    List<ClaimStatusHistory> findByClaim_ClaimIdOrderByChangedAtAsc(Long claimId);
}
