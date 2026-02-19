package com.example.demo.controller;
import com.example.demo.DTO.PolicyDTO;
import com.example.demo.model.Policy;
import com.example.demo.model.Users;
import com.example.demo.repository.UserRepo;
import com.example.demo.service.PolicyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/policy")
public class PolicyController {

    @Autowired
    private PolicyService policyService;
    @Autowired
    private UserRepo userRepo;

    @GetMapping()
    public String displayPolicies(Model model, @AuthenticationPrincipal UserDetails userDetails){
        if (userDetails != null) {
            Users currentUser = userRepo.findByEmail(userDetails.getUsername());
            if (currentUser != null) {
                model.addAttribute("userRole", currentUser.getRole());
                model.addAttribute("name",currentUser.getName());
                System.out.println(currentUser);
                System.out.println(currentUser.getRole());
            }
        }
        return "addpolicy";
    }


    @PostMapping("/add")
    @ResponseBody
    public String putPoliciesnDB(@RequestBody PolicyDTO policy){
        policyService.addPolicyToRepo(policy);
        System.out.println("User not found.");
        return "Policy Added Successfully";
    }

    @GetMapping("/get")
    @ResponseBody
    public List<PolicyDTO> getPolicies(@AuthenticationPrincipal UserDetails userDetails) {
        Users currentUser = userRepo.findByEmail(userDetails.getUsername());
        System.out.println(currentUser.getRole());
        List<PolicyDTO> policies = null;
        List<Policy> allPolicies = null;
        if (currentUser != null && currentUser.getRole().equals("CUSTOMER")) {
            allPolicies = policyService.getAllPolicies(currentUser.getId());
        }
        else if (currentUser != null && currentUser.getRole().equals("ADMIN")) {
            allPolicies = policyService.getAll();
        }
        else {
            System.out.println("User not found.");
        }
        policies=allPolicies.stream()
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
        return policies;
    }

    @GetMapping("/goToHome")
    public String goToHome()
    {
        return "redirect:/";
    }
}
