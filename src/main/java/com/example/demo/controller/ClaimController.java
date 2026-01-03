package com.example.demo.controller;

import com.example.demo.DTO.ClaimPolicyDTO;
import com.example.demo.DTO.PolicyDTO;
import com.example.demo.model.Claims;
import com.example.demo.model.Users;
import com.example.demo.repository.UserRepo;
import com.example.demo.service.ClaimService;
import com.example.demo.service.PolicyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/claim")
public class ClaimController {

    @Autowired
    private ClaimService service;

    @Autowired
    private PolicyService policyService;
    @Autowired

    private UserRepo userRepo;


    @PostMapping("/submit-claim-request")
    @ResponseBody
    public String submitClaimDetails(@RequestBody ClaimPolicyDTO claimPolicyDTO){
        service.addClaimToDB(claimPolicyDTO);
        return "Claim submitted successfully!";
    }

    @GetMapping()
    public String getClaimDetail(@AuthenticationPrincipal UserDetails userDetails, Model model){
        Users currentUser = userRepo.findByEmail(userDetails.getUsername());
        List<PolicyDTO> policies = null;
        if (currentUser != null) {
            model.addAttribute("userRole",currentUser.getRole());
            policies = policyService.getAllPolicies(currentUser.getId()).stream()
                    .map(policy -> new PolicyDTO(
                            policy.getPolicyId(),
                            policy.getPolicyNumber(),
                            policy.getPolicyStatus(),
                            policy.getPremiumAmount(),
                            policy.getStartDate(),
                            policy.getEndDate(),
                            policy.getCustomer().getId(),
                            policy.getVehicle().getVehicleId()
                    )).toList();
        } else {
            System.out.println("User not found.");
        }
        model.addAttribute("policies",policies);
        System.out.println(policies);
        model.addAttribute("name",currentUser.getName());
        return "claim";
    }

    @GetMapping("/count")
    @ResponseBody
    public int getClaimCount(){
        return  service.getCountOfClaims();
    }

    @GetMapping("/coverage")
    @ResponseBody
    public int getClaimCoverage(){
        int coverageVal = service.getClaimCoverage();
        return coverageVal;
    }

}