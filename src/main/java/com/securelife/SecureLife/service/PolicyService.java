package com.securelife.SecureLife.service;


import com.securelife.SecureLife.entity.Policy;
import com.securelife.SecureLife.repository.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PolicyService {

    @Autowired
    private PolicyRepository policyRepository;

    public Policy registerPolicy(Policy policy) {
        if (policyRepository.findByPolicyNumber(policy.getPolicyNumber()).isPresent()) {
            throw new RuntimeException("Policy number already exists");
        }

        return policyRepository.save(policy);
    }

    private Policy getAllPolicies() {
        Policy policy = new Policy();

        return policy;
    }


    public Policy getPolicyById(Long id) {
        return policyRepository.findById(id).orElseThrow(()  -> new RuntimeException("Policy id not found"));
    }

    private Policy getPolicyByNumber(String number) {
        Policy policy = new Policy();
        return policy;
    }


}
