package com.example.demo.service;

import com.example.demo.model.Policy;
import com.example.demo.model.PolicyStatus;
import com.example.demo.model.Renewal;
import com.example.demo.model.RenewalStatus;
import com.example.demo.repository.PolicyRepo;
import com.example.demo.repository.RenewalRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class RenewalServiceTest {

    @Mock
    private PolicyRepo policyRepo;

    @Mock
    private RenewalRepo renewalRepo;

    @InjectMocks
    private RenewalService renewalService;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllPoliciesToRenew_ShouldReturnListOfPolicies() {
        Integer customerId = 1;
        Policy policy1 = new Policy();
        policy1.setPolicyId(1);
        policy1.setPolicyStatus(PolicyStatus.ACTIVE);
        Policy policy2 = new Policy();
        policy2.setPolicyId(2);
        policy2.setPolicyStatus(PolicyStatus.ACTIVE);

        List<Policy> expectedPolicies = Arrays.asList(policy1, policy2);
        when(policyRepo.getAllPoliciesForRenewal(PolicyStatus.ACTIVE, customerId)).thenReturn(expectedPolicies);

        List<Policy> actualPolicies = renewalService.getAllPoliciesToRenew(customerId);
        assertNotNull(actualPolicies);
        assertEquals(2, actualPolicies.size());
        assertEquals(expectedPolicies, actualPolicies);
        verify(policyRepo, times(1)).getAllPoliciesForRenewal(PolicyStatus.ACTIVE, customerId);
    }

    @Test
    void getAllPoliciesToRenew_ShouldReturnEmptyList_WhenNoPoliciesToRenew() {

        Integer customerId = 1;
        when(policyRepo.getAllPoliciesForRenewal(PolicyStatus.ACTIVE, customerId)).thenReturn(Collections.emptyList());

        List<Policy> actualPolicies = renewalService.getAllPoliciesToRenew(customerId);

        assertNotNull(actualPolicies);
        assertTrue(actualPolicies.isEmpty());
        verify(policyRepo, times(1)).getAllPoliciesForRenewal(PolicyStatus.ACTIVE, customerId);
    }

    @Test
    void processPolicyRenewal_ShouldCreateRenewalAndChangePolicyStatus() {
        Integer policyId = 10;
        Long premiumAmount = 5000L;

        Policy mockPolicy = new Policy();
        mockPolicy.setPolicyId(policyId);
        mockPolicy.setPremiumAmount(premiumAmount);
        mockPolicy.setPolicyStatus(PolicyStatus.ACTIVE); // Initial status

        when(policyRepo.findByPolicyId(policyId)).thenReturn(Optional.of(mockPolicy));
        when(renewalRepo.save(any(Renewal.class))).thenReturn(new Renewal());
        when(policyRepo.save(any(Policy.class))).thenReturn(new Policy());


        renewalService.processPolicyRenewal(policyId);


        verify(policyRepo, times(1)).findByPolicyId(policyId);

        ArgumentCaptor<Renewal> renewalCaptor = ArgumentCaptor.forClass(Renewal.class);
        verify(renewalRepo, times(1)).save(renewalCaptor.capture());
        Renewal capturedRenewal = renewalCaptor.getValue();

        assertNotNull(capturedRenewal);
        assertEquals(mockPolicy, capturedRenewal.getPolicy(), "Renewal should be linked to the correct policy");
        assertEquals(RenewalStatus.PENDING, capturedRenewal.getRenewalStatus(), "Renewal status should be PENDING");
        assertEquals(premiumAmount, capturedRenewal.getNewAmount(), "New amount should be copied from policy premium amount");
        assertNotNull(capturedRenewal.getRenewalDate(), "Renewal date should be set");

        ArgumentCaptor<Policy> policyCaptor = ArgumentCaptor.forClass(Policy.class);
        verify(policyRepo, times(1)).save(policyCaptor.capture());
        Policy capturedPolicy = policyCaptor.getValue();

        assertNotNull(capturedPolicy);
        assertEquals(PolicyStatus.PROCESSING, capturedPolicy.getPolicyStatus(), "Policy status should be updated to PROCESSING");
        assertEquals(policyId, capturedPolicy.getPolicyId(), "Policy ID should remain unchanged");

        inOrder(policyRepo, renewalRepo).verify(renewalRepo).save(any(Renewal.class));
        inOrder(policyRepo, renewalRepo).verify(policyRepo).save(any(Policy.class));
    }

    @Test
    void processPolicyRenewal_ShouldThrowRuntimeException_WhenPolicyNotFound() {

        Integer nonExistentPolicyId = 99;
        when(policyRepo.findByPolicyId(nonExistentPolicyId)).thenReturn(Optional.empty());


        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            renewalService.processPolicyRenewal(nonExistentPolicyId);
        });

        assertEquals("Policy with ID " + nonExistentPolicyId + " not found.", thrown.getMessage());
        verify(policyRepo, times(1)).findByPolicyId(nonExistentPolicyId);
        verify(renewalRepo, never()).save(any(Renewal.class));
        verify(policyRepo, never()).save(any(Policy.class));
    }
}