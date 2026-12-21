package com.securelife.SecureLife.service;


import com.securelife.SecureLife.entity.Policy;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

@Service
public class PolicyService {

    private Policy getAllPolicies() {
        Policy policy = new Policy();

        return policy;
    }


    private Policy getPolicyById(Long id) {
        Policy policy = new Policy();
        return policy;
    }

    private Policy getPolicyByNumber(String number) {
        Policy policy = new Policy();
        return policy;
    }


}
