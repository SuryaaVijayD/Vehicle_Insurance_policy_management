package com.example.demo.service;

import com.example.demo.DTO.VehicleDTO;
import com.example.demo.model.Users;
import com.example.demo.model.VehicleTypeList;
import com.example.demo.model.Vehicles;
import com.example.demo.repository.UserRepo;
import com.example.demo.repository.VehicleRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class VehicleServiceTest {

    @Mock
    private VehicleRepo vehicleRepo;

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllVehiclesById_ShouldReturnListOfVehiclesForGivenCustomerId() {

        Integer customerId = 1;
        Users customer = new Users();
        customer.setId(customerId);

        Vehicles vehicle1 = new Vehicles();
        vehicle1.setVehicleId(1L);
        vehicle1.setRegistrationNumber("ABC1234");
        vehicle1.setCustomer(customer);

        Vehicles vehicle2 = new Vehicles();
        vehicle2.setVehicleId(2L);
        vehicle2.setRegistrationNumber("XYZ5678");
        vehicle2.setCustomer(customer);

        List<Vehicles> expectedVehicles = Arrays.asList(vehicle1, vehicle2);
        when(vehicleRepo.findAllByCustomerId(customerId)).thenReturn(expectedVehicles);


        List<Vehicles> actualVehicles = vehicleService.getAllVehiclesById(customerId);


        assertNotNull(actualVehicles);
        assertEquals(2, actualVehicles.size());
        assertEquals(expectedVehicles, actualVehicles);
        verify(vehicleRepo, times(1)).findAllByCustomerId(customerId);
    }

    @Test
    void getAllVehiclesById_ShouldReturnEmptyList_WhenNoVehiclesFoundForCustomerId() {

        Integer customerId = 99;
        when(vehicleRepo.findAllByCustomerId(customerId)).thenReturn(Collections.emptyList());


        List<Vehicles> actualVehicles = vehicleService.getAllVehiclesById(customerId);


        assertNotNull(actualVehicles);
        assertTrue(actualVehicles.isEmpty());
        verify(vehicleRepo, times(1)).findAllByCustomerId(customerId);
    }

    @Test
    void addVehicleToRepo_ShouldAddVehicle_WhenRegistrationNumberIsNotPresent() {

        Integer userId = 1;
        Users currentUser = new Users();
        currentUser.setId(userId);
        currentUser.setName("Test User");

        VehicleDTO vehicleDTO = new VehicleDTO("NEWREG123", "CAR", 5);

        when(userRepo.findById(userId)).thenReturn(Optional.of(currentUser));
        when(vehicleRepo.findByRegistrationNumber(vehicleDTO.getRegistrationNumber())).thenReturn(Optional.empty());
        vehicleService.addVehicleToRepo(vehicleDTO, userId);
        verify(userRepo, times(1)).findById(userId);
        verify(vehicleRepo, times(1)).findByRegistrationNumber(vehicleDTO.getRegistrationNumber());
        ArgumentCaptor<Vehicles> vehicleCaptor = ArgumentCaptor.forClass(Vehicles.class);
        verify(vehicleRepo, times(1)).save(vehicleCaptor.capture());
        Vehicles capturedVehicle = vehicleCaptor.getValue();

        assertNotNull(capturedVehicle);
        assertEquals(vehicleDTO.getRegistrationNumber(), capturedVehicle.getRegistrationNumber());
        assertEquals(vehicleDTO.getVehicleAge(), capturedVehicle.getVehicleAge());
        assertEquals(VehicleTypeList.CAR, capturedVehicle.getVehicleType());
        assertEquals(currentUser, capturedVehicle.getCustomer());
        assertEquals(LocalDate.now(), capturedVehicle.getCreated_at());
    }

    @Test
    void addVehicleToRepo_ShouldNotAddVehicle_WhenRegistrationNumberIsAlreadyPresent() {

        Integer userId = 1;
        Users currentUser = new Users();
        currentUser.setId(userId);

        VehicleDTO vehicleDTO = new VehicleDTO("EXISTING456", "BIKE", 2);

        Vehicles existingVehicle = new Vehicles();
        existingVehicle.setRegistrationNumber("EXISTING456");


        when(userRepo.findById(userId)).thenReturn(Optional.of(currentUser));
        when(vehicleRepo.findByRegistrationNumber(vehicleDTO.getRegistrationNumber())).thenReturn(Optional.of(existingVehicle));

        vehicleService.addVehicleToRepo(vehicleDTO, userId);
        verify(userRepo, times(1)).findById(userId);

        verify(vehicleRepo, times(1)).findByRegistrationNumber(vehicleDTO.getRegistrationNumber());
        verify(vehicleRepo, never()).save(any(Vehicles.class));
    }

    @Test
    void addVehicleToRepo_ShouldThrowNoSuchElementException_WhenUserNotFound() {

        Integer userId = 99;
        VehicleDTO vehicleDTO = new VehicleDTO("SOMEVEHICLE", "BUS", 10);

        when(userRepo.findById(userId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> {
            vehicleService.addVehicleToRepo(vehicleDTO, userId);
        }, "Should throw NoSuchElementException if user is not found");

        verify(userRepo, times(1)).findById(userId);
        verify(vehicleRepo, never()).findByRegistrationNumber(anyString());
        verify(vehicleRepo, never()).save(any(Vehicles.class));
    }


    @Test
    void getByVehicleId_ShouldReturnVehicle_WhenFound() {

        Long vehicleId = 1L;
        Vehicles expectedVehicle = new Vehicles();
        expectedVehicle.setVehicleId(vehicleId);
        expectedVehicle.setRegistrationNumber("TESTVEHICLE");

        when(vehicleRepo.findByVehicleId(vehicleId)).thenReturn(Optional.of(expectedVehicle));

        Vehicles actualVehicle = vehicleService.getByVehicleId(vehicleId);
        assertNotNull(actualVehicle);
        assertEquals(expectedVehicle, actualVehicle);
        verify(vehicleRepo, times(1)).findByVehicleId(vehicleId);
    }

    @Test
    void getByVehicleId_ShouldThrowNoSuchElementException_WhenNotFound() {

        Long vehicleId = 99L;
        when(vehicleRepo.findByVehicleId(vehicleId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> {
            vehicleService.getByVehicleId(vehicleId);
        }, "Should throw NoSuchElementException if vehicle is not found");

        verify(vehicleRepo, times(1)).findByVehicleId(vehicleId);
    }

    @Test
    void getAllVehicles_ShouldReturnListOfAllVehicles() {

        Vehicles vehicle1 = new Vehicles();
        vehicle1.setVehicleId(1L);
        vehicle1.setRegistrationNumber("V1");
        Vehicles vehicle2 = new Vehicles();
        vehicle2.setVehicleId(2L);
        vehicle2.setRegistrationNumber("V2");

        List<Vehicles> expectedVehicles = Arrays.asList(vehicle1, vehicle2);
        when(vehicleRepo.findAll()).thenReturn(expectedVehicles);

        List<Vehicles> actualVehicles = vehicleService.getAllVehicles();

        assertNotNull(actualVehicles);
        assertEquals(2, actualVehicles.size());
        assertEquals(expectedVehicles, actualVehicles);
        verify(vehicleRepo, times(1)).findAll();
    }

    @Test
    void getAllVehicles_ShouldReturnEmptyList_WhenNoVehiclesExist() {

        when(vehicleRepo.findAll()).thenReturn(Collections.emptyList());

        List<Vehicles> actualVehicles = vehicleService.getAllVehicles();

        assertNotNull(actualVehicles);
        assertTrue(actualVehicles.isEmpty());
        verify(vehicleRepo, times(1)).findAll();
    }
}