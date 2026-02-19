package com.example.demo.controller;

import com.example.demo.DTO.PolicyAutofillDTO;
import com.example.demo.DTO.PremiumDTO;
import com.example.demo.model.Vehicles;
import com.example.demo.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
// import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/premium")
public class PremiumController {

    @Autowired
    VehicleService vehicleService;


    public double getBaseRate(Integer vehicleAge)
    {
        double baseRate;
        if(vehicleAge<=2)
            baseRate = 0.01;
        else if(vehicleAge<=4)
            baseRate = 0.02;
        else if(vehicleAge<=6)
            baseRate = 0.03;
        else if(vehicleAge<=8)
            baseRate = 0.04;
        else
            baseRate = 0.05;
        System.out.println(baseRate);
        return baseRate;
    }

    public double getCurrentMarketPrice(String vehicleType , Integer vehicleAge)
    {
        double marketPrice = 0;
        if(vehicleType.equals("CAR")) {
            marketPrice = 600000;
        }
        else if(vehicleType.equals("BIKE")) {
            marketPrice = 150000;
        }
        else if(vehicleType.equals("TRUCK")) {
            marketPrice = 700000;
        }
        double baseRate = getBaseRate(vehicleAge);
        marketPrice = marketPrice - (2*baseRate*marketPrice);
        System.out.println(marketPrice);
        return marketPrice;
    }

    public Integer getAddOn(String vehicleType)
    {
        Integer addOn = 0;
        if(vehicleType.equals("CAR")) {
            addOn = 4000;
        }
        else if(vehicleType.equals("BIKE")) {
            addOn = 2000;
        }
        else if(vehicleType.equals("TRUCK")) {
            addOn = 6000;
        }
        return addOn;
    }

    @PostMapping("/calculate")
    @ResponseBody
    public double calculatePremium(@RequestBody PremiumDTO premium)
    {
        double premiumAmount;
        Vehicles vehicle = vehicleService.getByVehicleId(premium.getVehicleId());
        Integer vehicleAge = vehicle.getVehicleAge();
        String vehicleType = String.valueOf(vehicle.getVehicleType());
        double baseRate = getBaseRate(vehicleAge);
        double currentMarketValue = getCurrentMarketPrice(vehicleType,vehicleAge);
        double timeFactor = premium.getPolicyDuration()>1?0.95:1;
        Integer addOn;
        if(premium.getAddOn().equals("Yes")) {
            addOn = getAddOn(vehicleType);
        }
        else {
            addOn = 0;
        }
        premiumAmount = ((baseRate*currentMarketValue)+addOn)*timeFactor*(premium.getPolicyDuration());
        System.out.println(premiumAmount);
        return premiumAmount;
    }

    @PostMapping("/sendToPolicy")
    @ResponseBody
    public PolicyAutofillDTO sendToPolicy(@RequestBody PolicyAutofillDTO autofillDTO)
    {
        Vehicles vehicle = vehicleService.getByVehicleId(autofillDTO.getVehicleId());
        autofillDTO.setCustomerId(vehicle.getCustomer().getId());
        return autofillDTO;
    }
}
