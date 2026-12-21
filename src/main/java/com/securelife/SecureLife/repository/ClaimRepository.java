package com.securelife.SecureLife.repository;

import com.securelife.SecureLife.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
}
