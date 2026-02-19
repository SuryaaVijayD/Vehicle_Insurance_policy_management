package com.example.demo.service;

import com.example.demo.model.Policy;
import com.example.demo.model.PolicyStatus;
import com.example.demo.model.Renewal;
import com.example.demo.model.RenewalStatus;
import com.example.demo.repository.PolicyRepo;
import com.example.demo.repository.RenewalRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class RenewalService {

    @Autowired
    private PolicyRepo policyRepo;

    @Autowired
    private RenewalRepo renewalRepo;

    public List<Policy> getAllPoliciesToRenew(Integer customerId){
        return policyRepo.getAllPoliciesForRenewal(PolicyStatus.ACTIVE,customerId);
    }

    @Transactional
    public void processPolicyRenewal(Integer policyId) {

        System.out.println("service called");
        Optional<Policy> optionalPolicy = policyRepo.findByPolicyId(policyId);

        if (optionalPolicy.isEmpty()) {
            throw new RuntimeException("Policy with ID " + policyId + " not found.");
        }

        Policy policy = optionalPolicy.get();

        Renewal renewal = new Renewal();
        renewal.setPolicy(policy);
        renewal.setRenewalDate(new Date());
        renewal.setRenewalStatus(RenewalStatus.PENDING);
        renewal.setNewAmount(policy.getPremiumAmount());

        renewalRepo.save(renewal);
        System.out.println("Status changed in renewal");
        policy.setPolicyStatus(PolicyStatus.PROCESSING);
        policyRepo.save(policy);
        System.out.println("Status changed in policy");
    }

}
