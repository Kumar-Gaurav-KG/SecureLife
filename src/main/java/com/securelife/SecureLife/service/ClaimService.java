package com.securelife.SecureLife.service;


import com.securelife.SecureLife.entity.Claim;
import com.securelife.SecureLife.entity.ClaimStatusHistory;
import com.securelife.SecureLife.entity.Policy;
import com.securelife.SecureLife.enums.ClaimStatus;
import com.securelife.SecureLife.enums.InsuranceType;
import com.securelife.SecureLife.repository.ClaimRepository;
import com.securelife.SecureLife.repository.ClaimStatusHistoryRepository;
import com.securelife.SecureLife.repository.PolicyRepository;
import com.securelife.SecureLife.specification.ClaimSpecification;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
            claim.getIncidentDate().isAfter(policy.getEndDate())) {

            throw new RuntimeException("Incident date is outside policy period ");
        }

        // 3. Validate claim amount
        if (claim.getClaimAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Claim amount must be greater than zero");
        }

        if (claim.getClaimAmount().compareTo(policy.getCoverageAmount()) > 0) {
            throw new RuntimeException("Claim amount exceeds policy coverage");
        }

        // 4. Associate claim with Policy
        claim.setPolicy(policy);

        // 5. Set initial status
        claim.setStatus(ClaimStatus.SUBMITTED);

        // 6. Save claim
        Claim savedClaim = claimRepository.save(claim);

        // 7. Create initial status history
        ClaimStatusHistory history = new ClaimStatusHistory();

        history.setClaim(savedClaim);
        history.setOldStatus(null);
        history.setNewStatus(ClaimStatus.SUBMITTED);
        history.setChangedAt(LocalDateTime.now());
        history.setNote("Claim submitted successfully");

        // 8. save history
        claimStatusHistoryRepository.save(history);

        return savedClaim;

    }

    public Claim getClaimById(Long id) {
        return claimRepository.findById(id).orElseThrow(() -> new RuntimeException("Claim not found"));
    }

    public List<Claim> getClaims(
            String policyNumber,
            ClaimStatus status,
            InsuranceType insuranceType,
            LocalDateTime startDate,
            LocalDateTime endDate,
            String sortBy,
            String sortDirection
    ){

        Specification<Claim> specification = (root, query, criteriaBuilder) ->
                criteriaBuilder.conjunction();

        if (policyNumber != null && !policyNumber.isBlank()) {
            specification = specification.and(
                    ClaimSpecification.hasPolicyNumber(policyNumber)
            );
        }

        if (status != null) {
            specification = specification.and(ClaimSpecification.hasStatus(status));
        }

        if (insuranceType != null) {
            specification = specification.and(ClaimSpecification.hasInsuranceType(insuranceType));
        }

        if (startDate != null && endDate != null) {
            specification = specification.and(
                    ClaimSpecification.submittedBetween(startDate, endDate)
            );
        } else if (startDate != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.greaterThanOrEqualTo(
                                    root.get("submittedAt"), startDate
                            )
            );
        } else if (endDate != null) {
            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.lessThanOrEqualTo(
                                    root.get("submittedAt"), endDate
                            )
            );
        }

        String field = "submittedAt";
        Sort.Direction direction = Sort.Direction.DESC;

        // Allow only supported sorting fields
        if ("claimAmount".equalsIgnoreCase(sortBy)) {
            field = "claimAmount";
        } else if ("submittedAt".equalsIgnoreCase(sortBy)) {
            field = "submittedAt";
        }

        // Determine sorting direction
        if ("ASC".equalsIgnoreCase(sortDirection)) {
            direction = Sort.Direction.ASC;
        }

        Sort sort = Sort.by(direction, field);

        return claimRepository.findAll(specification, sort);
    }


    @Transactional
    public Claim updateClaimStatus(Long claimId, ClaimStatus newStatus){

        // 1. Find claim
        Claim claim = claimRepository.findById(claimId).orElseThrow(() -> new RuntimeException("Claim not found"));

        // 2. Get current status
        ClaimStatus oldStatus = claim.getStatus();

        if (newStatus == null){
            throw new RuntimeException("New status cannot be null");
        }

        // 3. Validate status transition
        boolean validTransition = switch (oldStatus) {
            case SUBMITTED -> newStatus == ClaimStatus.UNDER_REVIEW;

            case UNDER_REVIEW -> newStatus == ClaimStatus.APPROVED ||
                    newStatus == ClaimStatus.REJECTED;

            case APPROVED -> newStatus == ClaimStatus.SETTLED;

            case REJECTED, SETTLED -> false;
        };

        if (!validTransition) {
            throw new RuntimeException(
                    "Invalid status transition " + oldStatus + " to " + newStatus
            );
        }

        // 4. Update claim status
        claim.setStatus(newStatus);

        // removing this since this is transaction and hibernate detects the update and updates when transaction commits
        // this is called dirty checking
        // claimRepository.save(claim);

        // 5. Create status history
        ClaimStatusHistory history = new ClaimStatusHistory();

        history.setClaim(claim);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedAt(LocalDateTime.now());
        history.setNote("Status changed from " + oldStatus + " to " + newStatus);

        // 6. Save history
        claimStatusHistoryRepository.save(history);

        return claim;
    }


    public List<ClaimStatusHistory> getClaimHistory(Long claimId) {
        // Verify claim exists
        claimRepository.findById(claimId).orElseThrow(() -> new RuntimeException("Claim not found"));

        return claimStatusHistoryRepository.findByClaim_ClaimIdOrderByChangedAtAsc(claimId);
    }

    public long getTotalClaims() {
        return claimRepository.count();
    }

    public BigDecimal getTotalClaimedAmount() {
        return claimRepository.findAll()
                .stream()
                .map(Claim::getClaimAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<ClaimStatus, Long> getClaimCountByStatus() {
        return claimRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Claim::getStatus,
                        Collectors.counting()
                ));
    }

    // get top 3 policy by claim count
    public List<Object[]> getTop3PoliciesByClaimCount() {
        return claimRepository.findTop3PoliciesByClaimCount(
                PageRequest.of(0, 3)
        );
    }

    public Claim getClaimByReference(String claimReference) {
        return claimRepository.findByClaimReference(claimReference)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Claim not found: " + claimReference
                        )
                );
    }
}
