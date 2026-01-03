package com.example.demo.controller;

import com.example.demo.DTO.GetUserByEmailDTO;
import com.example.demo.model.Policy;
import com.example.demo.model.Users;
import com.example.demo.repository.PolicyRepo;
import com.example.demo.repository.UserRepo;
import com.example.demo.service.FetchUserService;
import com.example.demo.service.PolicyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Controller
public class HomeController {

    @Autowired
    private FetchUserService fetchService;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PolicyService policyService;

    @Autowired
    private PolicyRepo policyRepo;

    @Autowired
    private UserRepo repo;

    @GetMapping("/")
    public String getHomePage(@AuthenticationPrincipal UserDetails userDetails, Model model)
    {
        Users currentUser = repo.findByEmail(userDetails.getUsername());
        if(currentUser != null){
            model.addAttribute("userRole",currentUser.getRole());
            model.addAttribute("name",currentUser.getName());
        }
        return "home";
    }

    @GetMapping("/get/all-users")
    @ResponseBody
    public List<Users> getalluser(){
        return fetchService.getAllUsers();
    }

    @PostMapping("/get/user")
    @ResponseBody
    public Users getUser(@RequestBody GetUserByEmailDTO email){
        return fetchService.getUserByEmail(email.getEmail());
    }

    @GetMapping("/policy/count")
    @ResponseBody
    public int getPolicyCount(@AuthenticationPrincipal UserDetails user){
        Users currentUser = userRepo.findByEmail(user.getUsername());
        if(Objects.equals(currentUser.getRole(), "ADMIN")){
            List<Policy> policiesList = policyRepo.findAll();
            return policiesList.size();
        }
        List<Policy> policyList = policyService.getAllPolicies(currentUser.getId());
        return policyList.size();
    }

    @GetMapping("/policy/coverage")
    @ResponseBody
    public int getAllPoliciesSum(@AuthenticationPrincipal UserDetails userDetails){
        Users currentUser = userRepo.findByEmail(userDetails.getUsername());
        Integer totalCoverage = 0;

        if(Objects.equals(currentUser.getRole(), "ADMIN")){
            Integer adminCoverage = policyRepo.calculateAllPolicies();
            totalCoverage = (adminCoverage != null) ? adminCoverage : 0;
        } else {
            Integer customerCoverage = policyRepo.calculateAllPoliciesForCustomer(currentUser.getId());
            totalCoverage = (customerCoverage != null) ? customerCoverage : 0;
        }
        return totalCoverage;
    }


}
