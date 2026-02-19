package com.example.demo.repository;

// import com.example.demo.model.Claims;
import com.example.demo.model.Policy;
import com.example.demo.model.PolicyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PolicyRepo extends JpaRepository<Policy,Long> {

    @Query("SELECT SUM(p.premiumAmount) FROM Policy p")
    Integer calculateAllPolicies();

    @Query("SELECT p from Policy p where p.policyStatus != :status and p.customer.id = :customerId")
    List<Policy> getAllPoliciesForRenewal(PolicyStatus status,Integer customerId);

    @Query("SELECT SUM(p.premiumAmount) FROM Policy p WHERE p.customer.id = :customerId")
    int calculateAllPoliciesForCustomer(@Param("customerId") Integer customerId);

    Optional<Policy> findByPolicyNumber(Long policyNumber);
    List<Policy> findAll();
    List<Policy> findAllByCustomerId(Integer CustId);
    Optional<Policy> findByPolicyId(Integer policyId);
    Optional<Object> findByCustomerIdAndVehicle_VehicleId(Integer customerId, Long vehicleId);
}
