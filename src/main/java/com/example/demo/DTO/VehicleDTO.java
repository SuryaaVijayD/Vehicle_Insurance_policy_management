package com.example.demo.DTO;


public class VehicleDTO {
    private String registrationNumber;
    private String vehicleType;
    private int vehicleAge;

    public VehicleDTO(String registrationNumber, String vehicleType, int vehicleAge) {
        this.registrationNumber = registrationNumber;
        this.vehicleType = vehicleType;
        this.vehicleAge = vehicleAge;
    }

    public VehicleDTO() {
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public int getVehicleAge() {
        return vehicleAge;
    }

    public void setVehicleAge(int vehicleAge) {
        this.vehicleAge = vehicleAge;
    }

}
