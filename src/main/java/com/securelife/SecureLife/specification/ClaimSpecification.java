package com.securelife.SecureLife.specification;

import com.securelife.SecureLife.entity.Claim;
import org.springframework.data.jpa.domain.Specification;
import com.securelife.SecureLife.enums.ClaimStatus;
import com.securelife.SecureLife.enums.InsuranceType;

import java.time.LocalDateTime;

public class ClaimSpecification {

    public static Specification<Claim> hasPolicyNumber(String policyNumber) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("policy").get("policyNumber"), policyNumber);
    }

    public static Specification<Claim> hasStatus(ClaimStatus status) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("status"), status);
    }

    public static Specification<Claim> hasInsuranceType(InsuranceType insuranceType) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("policy").get("insuranceType"), insuranceType);
    }

    public static Specification<Claim> submittedBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.between(root.get("submittedAt"), startDate, endDate);
    }


}
