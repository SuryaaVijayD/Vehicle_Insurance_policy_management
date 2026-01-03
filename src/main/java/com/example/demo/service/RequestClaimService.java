package com.example.demo.service;

import com.example.demo.model.Claims;
import com.example.demo.model.Policy;
import com.example.demo.model.PolicyStatus;
import com.example.demo.model.SubmitStatus;
import com.example.demo.repository.ClaimRepo;
import com.example.demo.repository.PolicyRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class RequestClaimService {

    @Autowired
    private ClaimRepo claimRepo;

    @Autowired
    private PolicyRepo policyRepo;

    public List<Claims> getAllClaims(){
        return claimRepo.findAll();
    }

    @Transactional
    public void acceptClaim(Integer claimId) {
        Optional<Claims> claimOptional = claimRepo.findById(claimId);

        if (claimOptional.isEmpty()) {
            throw new IllegalArgumentException("Claim with ID " + claimId + " not found.");
        }
        Claims claim = claimOptional.get();
        if (!Objects.equals(claim.getClaimStatus(), SubmitStatus.PENDING.toString())) {
            throw new IllegalStateException("Claim " + claimId + " cannot be accepted as its status is not PENDING. Current status: " + claim.getClaimStatus());
        }

        Claims claimDetails = claimOptional.get();
        Policy policyDetails =  policyRepo.findByPolicyId(claimDetails.getPolicyId()).get();

        policyDetails.setPolicyStatus(PolicyStatus.CLAIM);
        policyRepo.save(policyDetails);

        claim.setClaimStatus(SubmitStatus.APPROVED);
        claimRepo.save(claim);
    }

    public String ChangeStatusToApproved(){

        return null;
    }


    @Transactional
    public void rejectClaim(Integer claimId) {
        Optional<Claims> claimOptional = claimRepo.findById(claimId);
        if (claimOptional.isEmpty()) {
            throw new IllegalArgumentException("Claim with ID " + claimId + " not found.");
        }

        Claims claim = claimOptional.get();

        if (!Objects.equals(claim.getClaimStatus(), SubmitStatus.PENDING.toString())) {
            throw new IllegalStateException("Claim " + claimId + " cannot be rejected as its status is not PENDING. Current status: " + claim.getClaimStatus());
        }

        claim.setClaimStatus(SubmitStatus.REJECTED);
        claimRepo.save(claim);
    }
}