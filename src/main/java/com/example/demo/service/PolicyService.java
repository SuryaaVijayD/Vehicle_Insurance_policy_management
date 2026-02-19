package com.example.demo.service;

import com.example.demo.DTO.PolicyDTO;
import com.example.demo.model.*;
import com.example.demo.repository.PolicyRepo;
import com.example.demo.repository.UserRepo;
import com.example.demo.repository.VehicleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PolicyService {

    @Autowired
    private PolicyRepo policyRepo;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private VehicleRepo vehicleRepo;

    public List<Policy> getAllPolicies(Integer customerId){
        List<Policy> policies = policyRepo.findAllByCustomerId(customerId);
        System.out.println("Found policies for customer " + customerId + ": " + policies);
        return policies;
    }


    public void addPolicyToRepo(PolicyDTO policyObj){
        System.out.println(policyObj.getcustomerId());
        Users currentUser = userRepo.findById(policyObj.getcustomerId()).get();
        Optional<Vehicles> vehicle = vehicleRepo.findByVehicleId(policyObj.getVehicleId());
        Optional<Policy> existingPolicy = policyRepo
                .findByPolicyNumber(policyObj.getPolicyNumber());
        Vehicles currentVehicle = vehicle.get();
        if(existingPolicy.isEmpty()){
            Policy obj = new Policy();
            obj.setPolicyNumber(policyObj.getPolicyNumber());
            obj.setPremiumAmount(policyObj.getPremiumAmount());
            obj.setPolicyStatus(PolicyStatus.valueOf("ACTIVE"));
            obj.setStartDate(policyObj.getStartDate());
            obj.setEndDate(policyObj.getEndDate());
            obj.setCustomer(currentUser);
            obj.setVehicle(currentVehicle);
            policyRepo.save(obj);
        } else{
            System.out.println("Registration id is already present. Enter valid one");
        }
    }

    public boolean isPolicyNumberDuplicate(Long policyNumber) {
        return policyRepo.findByPolicyNumber(policyNumber).isPresent();
    }

    public boolean isPolicyForVehicleAndCustomerDuplicate(Integer customerId, Long vehicleId) {
        return policyRepo.findByCustomerIdAndVehicle_VehicleId(customerId, vehicleId).isPresent();
    }

    public List<Policy> getAll()
    {
        return policyRepo.findAll();
    }
}
