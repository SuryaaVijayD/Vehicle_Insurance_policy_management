package com.example.demo.controller;

import com.example.demo.model.Renewal;
// import com.example.demo.service.PolicyService;
import com.example.demo.service.RequestRenewalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class RequestRenewalController {

    @Autowired
    private RequestRenewalService requestRenewalService;

    @Autowired
    // private PolicyService policyService;

    @GetMapping("/get-renewal")
    @ResponseBody
    public List<Renewal> getAllRenewal(){
        return requestRenewalService.getAllRenewal();
    }

    @PostMapping("/renewals/accept/{renewalId}")
    public ResponseEntity<String> acceptRenewal(@PathVariable Long renewalId) {
        try {
            requestRenewalService.approveRenewal(renewalId);
            return ResponseEntity.ok("Renewal ID " + renewalId + " accepted successfully. Policy status updated to ACTIVE.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Failed to accept renewal ID " + renewalId + ": " + e.getMessage());
        }
    }

    @PostMapping("/renewals/reject/{renewalId}")
    public ResponseEntity<String> rejectRenewal(@PathVariable Long renewalId) {
        try {
            requestRenewalService.rejectRenewal(renewalId);
            return ResponseEntity.ok("Renewal ID " + renewalId + " rejected successfully. Policy status updated to REJECTED.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Failed to reject renewal ID " + renewalId + ": " + e.getMessage());
        }
    }
}