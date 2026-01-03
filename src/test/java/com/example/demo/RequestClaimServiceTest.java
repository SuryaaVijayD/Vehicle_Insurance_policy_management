package com.example.demo.service;

import com.example.demo.model.Claims;
import com.example.demo.model.Policy;
import com.example.demo.model.PolicyStatus;
import com.example.demo.model.SubmitStatus;
import com.example.demo.repository.ClaimRepo;
import com.example.demo.repository.PolicyRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class RequestClaimServiceTest {

    @Mock
    private ClaimRepo claimRepo;

    @Mock
    private PolicyRepo policyRepo;

    @InjectMocks
    private RequestClaimService requestClaimService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllClaims_ShouldReturnListOfClaims() {

        Claims claim1 = new Claims();
        claim1.setClaimId(1);
        claim1.setClaimStatus(SubmitStatus.PENDING);
        Claims claim2 = new Claims();
        claim2.setClaimId(2);
        claim2.setClaimStatus(SubmitStatus.APPROVED);

        List<Claims> expectedClaims = Arrays.asList(claim1, claim2);
        when(claimRepo.findAll()).thenReturn(expectedClaims);


        List<Claims> actualClaims = requestClaimService.getAllClaims();


        assertNotNull(actualClaims);
        assertEquals(2, actualClaims.size());
        assertEquals(expectedClaims, actualClaims);
        verify(claimRepo, times(1)).findAll();
    }

    @Test
    void getAllClaims_ShouldReturnEmptyList_WhenNoClaimsExist() {

        when(claimRepo.findAll()).thenReturn(Collections.emptyList());

        List<Claims> actualClaims = requestClaimService.getAllClaims();


        assertNotNull(actualClaims);
        assertTrue(actualClaims.isEmpty());
        verify(claimRepo, times(1)).findAll();
    }

    @Test
    void acceptClaim_ShouldChangeStatusToApprovedAndPolicyStatusToClaim() {

        Integer claimId = 1;
        Integer policyId = 101;

        Claims mockClaim = new Claims();
        mockClaim.setClaimId(claimId);
        mockClaim.setPolicyId(policyId);
        mockClaim.setClaimStatus(SubmitStatus.PENDING); // Initial status

        Policy mockPolicy = new Policy();
        mockPolicy.setPolicyId(policyId);
        mockPolicy.setPolicyStatus(PolicyStatus.ACTIVE); // Initial policy status

        when(claimRepo.findById(claimId)).thenReturn(Optional.of(mockClaim));
        when(policyRepo.findByPolicyId(policyId)).thenReturn(Optional.of(mockPolicy));
        when(claimRepo.save(any(Claims.class))).thenReturn(mockClaim); // Mock save return
        when(policyRepo.save(any(Policy.class))).thenReturn(mockPolicy); // Mock save return


        requestClaimService.acceptClaim(claimId);


        assertEquals(SubmitStatus.APPROVED.toString(), mockClaim.getClaimStatus(), "Claim status should be APPROVED");
        assertEquals(PolicyStatus.CLAIM, mockPolicy.getPolicyStatus(), "Policy status should be CLAIM");

        verify(claimRepo, times(1)).findById(claimId);
        verify(policyRepo, times(1)).findByPolicyId(policyId);
        verify(policyRepo, times(1)).save(mockPolicy); // Verify policy save
        verify(claimRepo, times(1)).save(mockClaim);   // Verify claim save
    }

    @Test
    void acceptClaim_ShouldThrowIllegalArgumentException_WhenClaimNotFound() {

        Integer claimId = 1;
        when(claimRepo.findById(claimId)).thenReturn(Optional.empty());


        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            requestClaimService.acceptClaim(claimId);
        });

        assertEquals("Claim with ID " + claimId + " not found.", thrown.getMessage());
        verify(claimRepo, times(1)).findById(claimId);
        verify(policyRepo, never()).findByPolicyId(any()); // Should not proceed to find policy
        verify(policyRepo, never()).save(any(Policy.class));
        verify(claimRepo, never()).save(any(Claims.class));
    }

    @Test
    void acceptClaim_ShouldThrowIllegalStateException_WhenClaimStatusIsNotPending() {

        Integer claimId = 1;
        Claims mockClaim = new Claims();
        mockClaim.setClaimId(claimId);
        mockClaim.setClaimStatus(SubmitStatus.APPROVED); // Not PENDING

        when(claimRepo.findById(claimId)).thenReturn(Optional.of(mockClaim));


        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            requestClaimService.acceptClaim(claimId);
        });

        assertEquals("Claim " + claimId + " cannot be accepted as its status is not PENDING. Current status: " + mockClaim.getClaimStatus(), thrown.getMessage());
        verify(claimRepo, times(1)).findById(claimId);
        verify(policyRepo, never()).findByPolicyId(any());
        verify(policyRepo, never()).save(any(Policy.class));
        verify(claimRepo, never()).save(any(Claims.class));
    }

    @Test
    void acceptClaim_ShouldThrowNoSuchElementException_WhenPolicyNotFoundForClaim() {

        Integer claimId = 1;
        Integer policyId = 101;

        Claims mockClaim = new Claims();
        mockClaim.setClaimId(claimId);
        mockClaim.setPolicyId(policyId);
        mockClaim.setClaimStatus(SubmitStatus.PENDING);

        when(claimRepo.findById(claimId)).thenReturn(Optional.of(mockClaim));

        when(policyRepo.findByPolicyId(policyId)).thenReturn(Optional.empty());



        assertThrows(java.util.NoSuchElementException.class, () -> {
            requestClaimService.acceptClaim(claimId);
        });

        verify(claimRepo, times(1)).findById(claimId);
        verify(policyRepo, times(1)).findByPolicyId(policyId);
        verify(policyRepo, never()).save(any(Policy.class)); // Policy should not be saved
        verify(claimRepo, never()).save(any(Claims.class));   // Claim should not be saved
    }

    @Test
    void rejectClaim_ShouldChangeStatusToRejected() {

        Integer claimId = 2;
        Claims mockClaim = new Claims();
        mockClaim.setClaimId(claimId);
        mockClaim.setClaimStatus(SubmitStatus.PENDING); // Initial status

        when(claimRepo.findById(claimId)).thenReturn(Optional.of(mockClaim));
        when(claimRepo.save(any(Claims.class))).thenReturn(mockClaim); // Mock save return


        requestClaimService.rejectClaim(claimId);


        assertEquals(SubmitStatus.REJECTED.toString(), mockClaim.getClaimStatus(), "Claim status should be REJECTED");
        verify(claimRepo, times(1)).findById(claimId);
        verify(claimRepo, times(1)).save(mockClaim);
    }

    @Test
    void rejectClaim_ShouldThrowIllegalArgumentException_WhenClaimNotFound() {

        Integer claimId = 2;
        when(claimRepo.findById(claimId)).thenReturn(Optional.empty());


        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            requestClaimService.rejectClaim(claimId);
        });

        assertEquals("Claim with ID " + claimId + " not found.", thrown.getMessage());
        verify(claimRepo, times(1)).findById(claimId);
        verify(claimRepo, never()).save(any(Claims.class));
    }

    @Test
    void rejectClaim_ShouldThrowIllegalStateException_WhenClaimStatusIsNotPending() {

        Integer claimId = 2;
        Claims mockClaim = new Claims();
        mockClaim.setClaimId(claimId);
        mockClaim.setClaimStatus(SubmitStatus.REJECTED); // Not PENDING

        when(claimRepo.findById(claimId)).thenReturn(Optional.of(mockClaim));


        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            requestClaimService.rejectClaim(claimId);
        });

        assertEquals("Claim " + claimId + " cannot be rejected as its status is not PENDING. Current status: " + mockClaim.getClaimStatus(), thrown.getMessage());
        verify(claimRepo, times(1)).findById(claimId);
        verify(claimRepo, never()).save(any(Claims.class));
    }
}