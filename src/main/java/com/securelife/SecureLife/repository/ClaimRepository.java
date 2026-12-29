package com.securelife.SecureLife.repository;

import com.securelife.SecureLife.entity.Claim;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public interface ClaimRepository extends JpaRepository<Claim, Long>, JpaSpecificationExecutor<Claim> {

    Optional<Claim> findByClaimReference(String claimReference);

    @Query("""
        SELECT c.policy.policyNumber, COUNT(c)
                FROM Claim c
                GROUP BY c.policy.policyNumber
                ORDER BY COUNT(c) DESC
        """)
    List<Object[]> findTop3PoliciesByClaimCount(Pageable pageable);
}
