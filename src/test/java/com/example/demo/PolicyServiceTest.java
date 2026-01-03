package com.example.demo;

import com.example.demo.DTO.PolicyDTO;
import com.example.demo.model.*;
import com.example.demo.repository.PolicyRepo;
import com.example.demo.repository.UserRepo;
import com.example.demo.repository.VehicleRepo;
import com.example.demo.service.PolicyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepo policyRepo;
    @Mock
    private UserRepo userRepo;
    @Mock
    private VehicleRepo vehicleRepo;

    @InjectMocks
    private PolicyService policyService;

    private PolicyDTO policyDTO;
    private Users testUser;
    private Vehicles testVehicle;
    private Policy testPolicy;

    @BeforeEach
    void setUp() {

        SecurityContextHolder.clearContext();

        testUser = new Users();
        testUser.setId(1);
        testUser.setRole(Role.ADMIN);
        testUser.setName("John");
        testUser.setEmail("john.doe@example.com");

        testVehicle = new Vehicles(
                100L,
                "KA01AB1234",
                VehicleTypeList.CAR,
                2,
                LocalDate.of(2023, 1, 1)
        );
        testVehicle.setCustomer(testUser);
        policyDTO = new PolicyDTO(
                null,
                123456789L,
                PolicyStatus.ACTIVE,
                1500L,
                Date.valueOf("2023-01-01"),
                Date.valueOf("2024-01-01"),
                testUser.getId(),
                testVehicle.getVehicleId()
        );

        testPolicy = new Policy();
        testPolicy.setPolicyNumber(policyDTO.getPolicyNumber());
        testPolicy.setPremiumAmount(policyDTO.getPremiumAmount());
        testPolicy.setPolicyStatus(PolicyStatus.ACTIVE);
        testPolicy.setStartDate(policyDTO.getStartDate());
        testPolicy.setEndDate(policyDTO.getEndDate());
        testPolicy.setCustomer(testUser);
        testPolicy.setVehicle(testVehicle);
    }

    @Test
    void getAllPolicies_shouldReturnPoliciesForCustomer() {
        Integer customerId = 1;
        when(policyRepo.findAllByCustomerId(customerId)).thenReturn(Collections.singletonList(testPolicy));
        List<Policy> policies = policyService.getAllPolicies(customerId);
        assertNotNull(policies);
        assertFalse(policies.isEmpty());
        assertEquals(1, policies.size());
        assertEquals(testPolicy.getPolicyNumber(), policies.get(0).getPolicyNumber());
        verify(policyRepo, times(1)).findAllByCustomerId(customerId);
    }

    @Test
    void getAllPolicies_shouldReturnEmptyListIfNoPoliciesFound() {
        Integer customerId = 2;
        when(policyRepo.findAllByCustomerId(customerId)).thenReturn(Collections.emptyList());
        List<Policy> policies = policyService.getAllPolicies(customerId);
        assertNotNull(policies);
        assertTrue(policies.isEmpty());
        verify(policyRepo, times(1)).findAllByCustomerId(customerId);
    }

    @Test
    void addPolicyToRepo_shouldAddPolicy_whenPolicyNumberIsNotDuplicate() {
        when(userRepo.findById(policyDTO.getcustomerId())).thenReturn(Optional.of(testUser));
        when(vehicleRepo.findByVehicleId(policyDTO.getVehicleId())).thenReturn(Optional.of(testVehicle));
        when(policyRepo.findByPolicyNumber(policyDTO.getPolicyNumber())).thenReturn(Optional.empty());
        when(policyRepo.save(any(Policy.class))).thenReturn(testPolicy);
        policyService.addPolicyToRepo(policyDTO);
        verify(userRepo, times(1)).findById(policyDTO.getcustomerId());
        verify(vehicleRepo, times(1)).findByVehicleId(policyDTO.getVehicleId());
        verify(policyRepo, times(1)).findByPolicyNumber(policyDTO.getPolicyNumber());
        verify(policyRepo, times(1)).save(any(Policy.class));
    }


    @Test
    void addPolicyToRepo_shouldThrowException_whenCustomerNotFound() {
        when(userRepo.findById(policyDTO.getcustomerId())).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> policyService.addPolicyToRepo(policyDTO));
        verify(userRepo, times(1)).findById(policyDTO.getcustomerId());
        verify(vehicleRepo, never()).findByVehicleId(anyLong());
        verify(policyRepo, never()).save(any(Policy.class));
    }

    @Test
    void addPolicyToRepo_shouldThrowException_whenVehicleNotFound() {
        when(userRepo.findById(policyDTO.getcustomerId())).thenReturn(Optional.of(testUser));
        when(vehicleRepo.findByVehicleId(policyDTO.getVehicleId())).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> policyService.addPolicyToRepo(policyDTO));
        verify(userRepo, times(1)).findById(policyDTO.getcustomerId());
        verify(vehicleRepo, times(1)).findByVehicleId(policyDTO.getVehicleId());
        verify(policyRepo, never()).save(any(Policy.class));
    }

    @Test
    void isPolicyNumberDuplicate_shouldReturnTrue_whenPolicyNumberExists() {
        Long policyNumber = 123456789L;
        when(policyRepo.findByPolicyNumber(policyNumber)).thenReturn(Optional.of(testPolicy));

        boolean isDuplicate = policyService.isPolicyNumberDuplicate(policyNumber);

        assertTrue(isDuplicate);
        verify(policyRepo, times(1)).findByPolicyNumber(policyNumber);
    }

    @Test
    void isPolicyNumberDuplicate_shouldReturnFalse_whenPolicyNumberDoesNotExist() {
        Long policyNumber = 987654321L;
        when(policyRepo.findByPolicyNumber(policyNumber)).thenReturn(Optional.empty());

        boolean isDuplicate = policyService.isPolicyNumberDuplicate(policyNumber);

        assertFalse(isDuplicate);
        verify(policyRepo, times(1)).findByPolicyNumber(policyNumber);
    }


    @Test
    void isPolicyForVehicleAndCustomerDuplicate_shouldReturnTrue_whenDuplicateExists() {
        Integer customerId = 1;
        Long vehicleId = 100L;
        when(policyRepo.findByCustomerIdAndVehicle_VehicleId(customerId, vehicleId)).thenReturn(Optional.of(testPolicy));
        boolean isDuplicate = policyService.isPolicyForVehicleAndCustomerDuplicate(customerId, vehicleId);
        assertTrue(isDuplicate);
        verify(policyRepo, times(1)).findByCustomerIdAndVehicle_VehicleId(customerId, vehicleId);
    }

    @Test
    void isPolicyForVehicleAndCustomerDuplicate_shouldReturnFalse_whenNoDuplicateExists() {
        Integer customerId = 1;
        Long vehicleId = 101L;
        when(policyRepo.findByCustomerIdAndVehicle_VehicleId(customerId, vehicleId)).thenReturn(Optional.empty());
        boolean isDuplicate = policyService.isPolicyForVehicleAndCustomerDuplicate(customerId, vehicleId);
        assertFalse(isDuplicate);
        verify(policyRepo, times(1)).findByCustomerIdAndVehicle_VehicleId(customerId, vehicleId);
    }

    @Test
    void getAll_shouldReturnAllPolicies() {
        List<Policy> allPolicies = Arrays.asList(testPolicy, new Policy());
        when(policyRepo.findAll()).thenReturn(allPolicies);
        List<Policy> retrievedPolicies = policyService.getAll();
        assertNotNull(retrievedPolicies);
        assertEquals(2, retrievedPolicies.size());
        verify(policyRepo, times(1)).findAll();
    }

    @Test
    void getAll_shouldReturnEmptyListIfNoPolicies() {
        when(policyRepo.findAll()).thenReturn(Collections.emptyList());
        List<Policy> retrievedPolicies = policyService.getAll();
        assertNotNull(retrievedPolicies);
        assertTrue(retrievedPolicies.isEmpty());
        verify(policyRepo, times(1)).findAll();
    }
}