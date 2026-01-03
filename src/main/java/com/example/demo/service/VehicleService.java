package com.example.demo.service;

import com.example.demo.DTO.VehicleDTO;
import com.example.demo.model.Users;
import com.example.demo.model.VehicleTypeList;
import com.example.demo.model.Vehicles;
import com.example.demo.repository.UserRepo;
import com.example.demo.repository.VehicleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class VehicleService {

    @Autowired
    private VehicleRepo vehicleRepo;
    @Autowired
    private UserRepo userRepo;

    public List<Vehicles> getAllVehiclesById(Integer customerId){
        List<Vehicles> vehicles = vehicleRepo.findAllByCustomerId(customerId);
        System.out.println("Found vehicles for customer " + customerId + ": " + vehicles);
        return vehicles;
    }


    public void addVehicleToRepo(VehicleDTO vehicleObj, Integer userId){
        Optional<Users> user = userRepo.findById(userId);
        Users currentUser = user.get();

        Optional<Vehicles> existingVehicle = vehicleRepo
                .findByRegistrationNumber(vehicleObj.getRegistrationNumber());
        if(existingVehicle.isEmpty()){
            Vehicles obj = new Vehicles();
            obj.setRegistrationNumber(vehicleObj.getRegistrationNumber());
            obj.setVehicleAge(vehicleObj.getVehicleAge());
            obj.setVehicleType(VehicleTypeList.valueOf(vehicleObj.getVehicleType().toUpperCase()));
            obj.setCreated_at(LocalDate.now());
            obj.setCustomer(currentUser);
            vehicleRepo.save(obj);
        } else{
            System.out.println("Registration id is already present. Enter valid one");
        }
    }

    public Vehicles getByVehicleId(Long vehicleId)
    {
       Optional<Vehicles> vehicle = vehicleRepo.findByVehicleId(vehicleId);
       return vehicle.get();
    }

    public List<Vehicles> getAllVehicles(){
        return vehicleRepo.findAll();
    }


}
