package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.PolicyRepo;
import com.example.demo.repository.RenewalRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequestRenewalService {

    @Autowired
    private RenewalRepo renewalRepo;

    @Autowired
    private PolicyRepo policyRepo;

    public List<Renewal> getAllRenewal(){
        return renewalRepo.findAllByRenewalStatus(RenewalStatus.PENDING);
    }

    @Transactional
    public void approveRenewal(Long renewalId) {
        Renewal renewal = renewalRepo.findById(renewalId)
                .orElseThrow(() -> new RuntimeException("Renewal not found with ID: " + renewalId));


        renewal.setRenewalStatus(RenewalStatus.COMPLETED);
        renewalRepo.save(renewal);


        Policy policy = policyRepo.findByPolicyId(renewal.getPolicy().getPolicyId())
                .orElseThrow(() -> new RuntimeException("Associated policy not found for renewal ID: " + renewalId));
        policy.setPolicyStatus(PolicyStatus.ACTIVE);
        policyRepo.save(policy);
    }

    @Transactional
    public void rejectRenewal(Long renewalId) {
        Renewal renewal = renewalRepo.findById(renewalId)
                .orElseThrow(() -> new RuntimeException("Renewal not found with ID: " + renewalId));


        renewal.setRenewalStatus(RenewalStatus.REJECTED);
        renewalRepo.save(renewal);


        Policy policy = policyRepo.findByPolicyId(renewal.getPolicy().getPolicyId())
                .orElseThrow(() -> new RuntimeException("Associated policy not found for renewal ID: " + renewalId));
        policy.setPolicyStatus(PolicyStatus.REJECTED);
        policyRepo.save(policy);
    }
}