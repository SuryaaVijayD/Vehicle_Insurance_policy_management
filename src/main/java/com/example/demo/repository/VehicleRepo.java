package com.example.demo.repository;

// import com.example.demo.model.Users;
import com.example.demo.model.Vehicles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepo extends JpaRepository<Vehicles,Long> {
    Optional<Vehicles> findByRegistrationNumber(String RegistrationNumber);
    List<Vehicles> findAllByCustomerId(Integer CustId);
    Optional<Vehicles> findByVehicleId(Long vehicleId);
    List<Vehicles> findAll();
}
