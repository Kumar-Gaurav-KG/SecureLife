package com.securelife.SecureLife.entity;


import com.securelife.SecureLife.enums.ClaimStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "claim")
@Getter
@Setter
public class Claim {

    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private Long claimId;

    private String claimReference;

    @ManyToOne
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    private LocalDateTime incidentDate;
    private LocalDateTime submittedAt;
    private BigDecimal claimAmount;
    private String claimReason;
    private String description;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;


}
