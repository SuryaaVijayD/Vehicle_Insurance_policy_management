package com.example.demo.model;

// import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
// import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "vehicles")
public class Vehicles {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long vehicleId;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    @JsonIgnore
    private Users customer;


    @OneToOne(mappedBy = "vehicle")
    @JsonIgnore
    private Policy policy;

    private String registrationNumber;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleTypeList vehicleType;

    private int vehicleAge;
    private LocalDate created_at;

    public Vehicles(Long vehicleId, String registrationNumber, VehicleTypeList vehicleType, int vehicleAge, LocalDate created_at) {
        this.vehicleId = vehicleId;
        this.registrationNumber = registrationNumber;
        this.vehicleType = vehicleType;
        this.vehicleAge = vehicleAge;
        this.created_at = created_at;
    }

    public Vehicles() {
    }


    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public Users getCustomer() {
        return customer;
    }

    public void setCustomer(Users customer) {
        this.customer = customer;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public VehicleTypeList getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleTypeList vehicleType) {
        this.vehicleType = vehicleType;
    }

    public int getVehicleAge() {
        return vehicleAge;
    }

    public void setVehicleAge(int vehicleAge) {
        this.vehicleAge = vehicleAge;
    }

    public LocalDate getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDate created_at) {
        this.created_at = created_at;
    }

}
