package com.securelife.SecureLife.service;


import com.securelife.SecureLife.entity.Claim;
import com.securelife.SecureLife.entity.Policy;
import com.securelife.SecureLife.enums.ClaimStatus;
import com.securelife.SecureLife.repository.ClaimRepository;
import com.securelife.SecureLife.repository.ClaimStatusHistoryRepository;
import com.securelife.SecureLife.repository.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private ClaimStatusHistoryRepository claimStatusHistoryRepository;

    @InjectMocks
    private ClaimService claimService;

    @Test
    void findByPolicyNumber() {

        // Create test data
        Claim claim = Claim.builder()
                .claimReference("CLM-1001")
                .claimAmount(new BigDecimal("25000.00"))
                .claimReason("Vehicle accident")
                .description("Accident damage")
                .status(ClaimStatus.SUBMITTED)
                .build();

        List<Claim> expectedClaims = List.of(claim);

        // Mock repository response
        when(claimRepository.findAll(
                any(Specification.class),
                any(Sort.class)
        )).thenReturn(expectedClaims);

        List<Claim> actualClaims = claimService.getClaims(
                "POL-1001",
                null,
                null,
                null,
                null,
                null,
                null
        );

        // Assert: verify the result
        assertSame(expectedClaims, actualClaims);

        verify(claimRepository).findAll(
                any(Specification.class),
                any(Sort.class)
        );
    }

    @Test
    void submitClaim_shouldRejectZeroClaimAmount() {

        // Create a valid policy
        Policy policy = new Policy();
        policy.setPolicyId(1L);
        policy.setPolicyNumber("POL-1001");
        policy.setStartDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        policy.setEndDate(LocalDateTime.of(2026, 12, 31, 23, 59));
        policy.setCoverageAmount(new BigDecimal("500000.00"));


        // Mock policy repository
        when(policyRepository.findById(1L))
                .thenReturn(Optional.of(policy));

        // Create a claim with zero amount
        Claim claim = Claim.builder()
                .claimReference("CLM-1002")
                .incidentDate(LocalDateTime.of(2026, 6, 15, 10, 0))
                .claimAmount(BigDecimal.ZERO)
                .claimReason("Vehicle accident")
                .description("Accident damage")
                .build();


        // expect validation exception
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> claimService.submitClaim(1L, claim)
        );

        // verify the expected error
        assertEquals(
                "Claim amount must be greater than zero",
                exception.getMessage()
        );

        // Verify that invalid claim was not saved
        verify(claimRepository, never()).save(any(Claim.class));
        verify(claimStatusHistoryRepository, never()).save(any());
    }
}
