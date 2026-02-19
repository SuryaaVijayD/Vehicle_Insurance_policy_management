package com.example.demo.controller;

import com.example.demo.DTO.VehicleDTO;
import com.example.demo.model.Users;
import com.example.demo.model.Vehicles;
import com.example.demo.repository.UserRepo;
// import com.example.demo.repository.VehicleRepo;
import com.example.demo.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/vehicles")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;
    @Autowired
    private UserRepo userRepo;

    @GetMapping()
    public String displayVehicles(Model model, @AuthenticationPrincipal UserDetails userDetails){
        if (userDetails != null) {
            Users currentUser = userRepo.findByEmail(userDetails.getUsername());
            if (currentUser != null) {
                model.addAttribute("userRole", currentUser.getRole());
                model.addAttribute("name",currentUser.getName());
                System.out.println(currentUser);
                System.out.println(currentUser.getRole());
            }
        }
        return "addvehicles";
    }

    @PostMapping("/add")
    @ResponseBody
    public String putVehiclesInDB(@RequestBody VehicleDTO vehicle, @AuthenticationPrincipal UserDetails userDetails){
        Users currentUser = userRepo.findByEmail(userDetails.getUsername());

        if (currentUser != null) {
            vehicleService.addVehicleToRepo(vehicle, currentUser.getId());
        } else {
            System.out.println("User not found.");
        }
        return "Vehicle Added Successfully";
    }

    @GetMapping("/get")
    @ResponseBody
    public List<Vehicles> getVehicles(@AuthenticationPrincipal UserDetails userDetails) {
        Users currentUser = userRepo.findByEmail(userDetails.getUsername());
        List<Vehicles> lst = null;
        if (currentUser != null && currentUser.getRole().equals("CUSTOMER")) {
            lst = vehicleService.getAllVehiclesById(currentUser.getId());
            for(Vehicles vehicle:lst)
                System.out.println(vehicle.getCustomer().getId());
        }
        else if (currentUser != null && currentUser.getRole().equals("ADMIN")) {
            lst = vehicleService.getAllVehicles();
            for(Vehicles vehicle:lst)
                System.out.println(vehicle.getCustomer().getId());
        }
        else {
            System.out.println("User not found.");
        }
        return lst;
    }

    @PostMapping("/getAll")
    @ResponseBody
    public List<Vehicles> getVehicles(@RequestBody Integer customerId) {
        List<Vehicles> lst = null;
        if (customerId != null) {
            lst = vehicleService.getAllVehiclesById(customerId);
        } else {
            System.out.println("User not found.");
        }
        for(Vehicles vehicle:lst)
            System.out.println(vehicle.getCustomer().getId());
        return lst;
    }

}
