package com.example.demo.controller;

import com.example.demo.model.Claims;
import com.example.demo.model.Users;
// import com.example.demo.repository.ClaimRepo;
import com.example.demo.repository.UserRepo;
import com.example.demo.service.RequestClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;


@Controller
@RequestMapping("/claimRequest")
public class RequestClaimController {

    @Autowired
    private UserRepo repo;

    @Autowired
    private RequestClaimService service;

    @GetMapping()
    public String getRequestClaim(@AuthenticationPrincipal UserDetails userDetails, Model model){
        Users currentUser = repo.findByEmail(userDetails.getUsername());
        if(currentUser != null){
            model.addAttribute("userRole",currentUser.getRole());
            model.addAttribute("name",currentUser.getName());
            List<Claims> allClaims = service.getAllClaims();
            model.addAttribute("claims", allClaims);
        }
        return "claimRequest";
    }

    @PostMapping("/accept/{claimId}")
    @ResponseBody
    public String acceptClaim(@PathVariable Integer claimId) {
        try {
            service.acceptClaim(claimId);
            return "Claim " + claimId + " accepted successfully!";
        } catch (Exception e) {
            return "Error accepting claim " + claimId + ": " + e.getMessage();
        }
    }

    @PostMapping("/reject/{claimId}")
    @ResponseBody
    public String rejectClaim(@PathVariable Integer claimId) {
        try {
            service.rejectClaim(claimId);
            return "Claim " + claimId + " rejected successfully!";
        } catch (Exception e) {
            return "Error rejecting claim " + claimId + ": " + e.getMessage();
        }
    }
}