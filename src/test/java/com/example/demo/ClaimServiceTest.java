package com.example.demo.service;

import com.example.demo.DTO.ClaimPolicyDTO;
import com.example.demo.model.Claims;
import com.example.demo.model.Policy;
import com.example.demo.model.PolicyStatus;
import com.example.demo.model.SubmitStatus;
import com.example.demo.repository.ClaimRepo;
import com.example.demo.repository.PolicyRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Date;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ClaimServiceTest {

    @Mock
    private ClaimRepo claimRepo;

    @Mock
    private PolicyRepo policyRepo;

    @InjectMocks
    private ClaimService claimService;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);
    }

    @Test
    void addClaimToDB_ShouldUpdatePolicyAndSaveClaim() {

        Integer policyId = 1;
        Long premiumAmount = 1000L;
        String claimReason = "Vehicle damaged due to an accident";
        Date endDate = new Date(System.currentTimeMillis()); // A sample date


        ClaimPolicyDTO claimPolicyDTO = new ClaimPolicyDTO();
        claimPolicyDTO.setId(policyId);
        claimPolicyDTO.setPremiumAmount(premiumAmount);
        claimPolicyDTO.setClaimReason(claimReason);
        claimPolicyDTO.setEndDate(endDate);

        Policy existingPolicy = new Policy();
        existingPolicy.setPolicyId(policyId);
        existingPolicy.setPolicyStatus(PolicyStatus.ACTIVE); // Initial status of the policy

        when(policyRepo.findByPolicyId(policyId)).thenReturn(Optional.of(existingPolicy));


        claimService.addClaimToDB(claimPolicyDTO);


        ArgumentCaptor<Policy> policyCaptor = ArgumentCaptor.forClass(Policy.class);
        verify(policyRepo, times(1)).save(policyCaptor.capture());
        Policy capturedPolicy = policyCaptor.getValue();

        assertEquals(PolicyStatus.PROCESSING, capturedPolicy.getPolicyStatus(), "Policy status should be updated to PROCESSING");
        assertEquals(policyId, capturedPolicy.getPolicyId(), "Policy ID should remain unchanged");

        ArgumentCaptor<Claims> claimsCaptor = ArgumentCaptor.forClass(Claims.class);
        verify(claimRepo, times(1)).save(claimsCaptor.capture());
        Claims capturedClaim = claimsCaptor.getValue();

        assertEquals(policyId, capturedClaim.getPolicyId(), "Claim should be associated with the correct policy ID");
        assertEquals(premiumAmount, capturedClaim.getClaimAmount(), "Claim amount should match premium amount from DTO");
        assertEquals(claimReason, capturedClaim.getClaimReason(), "Claim reason should match DTO");
        assertEquals(SubmitStatus.PENDING.toString(), capturedClaim.getClaimStatus(), "Claim status should be PENDING");
        assertEquals(endDate, capturedClaim.getClaimDate(), "Claim date should match policy end date from DTO");
        assertNotNull(capturedClaim.getClaimAt(), "Claim 'claimed at' timestamp should be set");
    }

    @Test
    void addClaimToDB_PolicyNotFound_ShouldThrowNoSuchElementException() {
        Integer nonExistentPolicyId = 99;
        ClaimPolicyDTO claimPolicyDTO = new ClaimPolicyDTO();
        claimPolicyDTO.setId(nonExistentPolicyId);

        when(policyRepo.findByPolicyId(nonExistentPolicyId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> {
            claimService.addClaimToDB(claimPolicyDTO);
        }, "Should throw NoSuchElementException if policy is not found");

        verify(policyRepo, never()).save(any(Policy.class));
        verify(claimRepo, never()).save(any(Claims.class));
    }
}