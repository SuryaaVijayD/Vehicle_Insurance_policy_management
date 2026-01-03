package com.example.demo.service;

import com.example.demo.DTO.ClaimPolicyDTO;
import com.example.demo.model.Claims;
import com.example.demo.model.Policy;
import com.example.demo.model.PolicyStatus;
import com.example.demo.model.SubmitStatus;
import com.example.demo.repository.ClaimRepo;
import com.example.demo.repository.PolicyRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;


@Service
public class ClaimService {

    @Autowired
    private ClaimRepo repository;

    @Autowired
    private PolicyRepo policyRepo;

    @Autowired
    private ClaimRepo claimRepo;

    public void addClaimToDB(ClaimPolicyDTO claims){

        Optional<Policy> currentPolicyData = policyRepo.findByPolicyId(claims.getId());
        Policy current = currentPolicyData.get();
        current.setPolicyStatus(PolicyStatus.PROCESSING);
        policyRepo.save(current);



        Claims clm = new Claims();
        clm.setClaimDate(claims.getEndDate());
        clm.setClaimAmount(claims.getPremiumAmount());
        clm.setClaimStatus(SubmitStatus.PENDING);
        clm.setPolicyId(claims.getId());
        clm.setClaimAt(new Date());
        clm.setClaimReason(claims.getClaimReason());
        repository.save(clm);
    }

    public int getCountOfClaims(){
        List<Claims> list = claimRepo.findAll();
        return list.size();
    }

    public int getClaimCoverage() {
        Integer sumOfClaims = claimRepo.calculateSumOfClaims();
        if (sumOfClaims == null) {
            return 0;
        }
        return sumOfClaims;
    }
}
