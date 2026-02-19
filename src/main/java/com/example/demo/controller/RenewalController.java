package com.example.demo.controller;

import com.example.demo.model.Policy;
import com.example.demo.model.Users;
import com.example.demo.repository.UserRepo;
// import com.example.demo.service.PolicyService;
import com.example.demo.service.RenewalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Objects;

@Controller
public class RenewalController {

    // @Autowired
    // private PolicyService policyService;


    @Autowired
    private RenewalService renewalService;

    @Autowired
    private UserRepo userRepo;

    @GetMapping("/renewal")
    public String getRenewalPage(){
        return "renewal";
    }

    @GetMapping("/renewal/all")
    @ResponseBody
    public List<Policy> getAllPolicies(@AuthenticationPrincipal UserDetails userDetails){
        Users currentUser = userRepo.findByEmail(userDetails.getUsername());
        if(Objects.equals(currentUser.getRole(),"ADMIN")){
            return null;
        }
        return renewalService.getAllPoliciesToRenew(currentUser.getId());
    }

    @PostMapping("/renew-policy")
    @ResponseBody
    public String renewPolicy(@RequestParam("policyId") Integer policyId){

        try {
            System.out.println("method called");
            renewalService.processPolicyRenewal(policyId);
            return "Policy ID " + policyId + " has been successfully submitted for renewal (Status: PENDING).";
        } catch (RuntimeException e) {
            System.err.println("Error renewing policy " + policyId + ": " + e.getMessage());
            return "Failed to renew policy ID " + policyId + ": " + e.getMessage();
        }
    }
}
