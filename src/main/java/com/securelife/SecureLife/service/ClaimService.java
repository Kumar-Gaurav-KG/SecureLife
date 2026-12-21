package com.securelife.SecureLife.service;


import com.securelife.SecureLife.entity.Claim;
import com.securelife.SecureLife.entity.ClaimStatusHistory;
import com.securelife.SecureLife.entity.Policy;
import com.securelife.SecureLife.enums.ClaimStatus;
import com.securelife.SecureLife.repository.ClaimRepository;
import com.securelife.SecureLife.repository.ClaimStatusHistoryRepository;
import com.securelife.SecureLife.repository.PolicyRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;
    private final ClaimStatusHistoryRepository claimStatusHistoryRepository;

    public ClaimService(
            ClaimRepository claimRepository,
            PolicyRepository  policyRepository,
            ClaimStatusHistoryRepository claimStatusHistoryRepository) {

        this.claimRepository = claimRepository;
        this.policyRepository = policyRepository;
        this.claimStatusHistoryRepository = claimStatusHistoryRepository;

    }


    @Transactional
    public Claim submitClaim(Long policyId, Claim claim){
        // 1. Does policy exist
        Policy policy = policyRepository.findById(policyId).orElseThrow(() -> new RuntimeException("policy not found"));

        // 2. validate incident date against policy dates
        if (claim.getIncidentDate().isBefore(policy.getStartDate()) ||
            claim.getIncidentDate().isEqual(policy.getEndDate())) {

            throw new RuntimeException("Incident date is outside policy period ");
        }

        // 3. Validate claim amount
        if (claim.getClaimAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("claim amount must be greater than zero");
        }

        if (claim.getClaimAmount().compareTo(policy.getCoverageAmount()) > 0) {
            throw new RuntimeException("Claim amount exceeds policy coverage");
        }

        // 4. Associate claim with Policy
        claim.setPolicy(policy);

        // 5. Set initial status
        claim.setStatus(ClaimStatus.SUBMITTED);

        // 6. Save claim
        return claimRepository.save(claim);

    }

    public Claim getClaimById(Long id) {
        return claimRepository.findById(id).orElseThrow(() -> new RuntimeException("Claim not found"));
    }

    private List<Claim> getAllClaims(){
        return claimRepository.findAll();
    }

    @Transactional
    public Claim updateClaimStatus(Claim claim, ClaimStatus claimStatus){

        return null;

    }

    public List<ClaimStatusHistory> getClaimHistory(Long claimId) {
        return claimStatusHistoryRepository.findAll();
    }
}
