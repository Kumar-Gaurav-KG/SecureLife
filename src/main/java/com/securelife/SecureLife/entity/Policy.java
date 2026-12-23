package com.securelife.SecureLife.entity;

import com.securelife.SecureLife.enums.InsuranceType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;


@Entity
@Table(name = "policy")
@Getter
@Setter
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long policyId;

    private String policyNumber;

    private String customerName;

    @Enumerated(EnumType.STRING)
    private InsuranceType insuranceType;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal premiumAmount;
    private BigDecimal coverageAmount;

    @OneToMany(mappedBy = "policy")
    private List<Claim> claims;
}
