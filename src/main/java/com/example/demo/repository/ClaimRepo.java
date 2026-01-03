package com.example.demo.repository;

import com.example.demo.model.Claims;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ClaimRepo extends JpaRepository<Claims, Integer> {
    Claims findByClaimId(Integer claimId);
    List<Claims> findAllByPolicyId(Integer policyId);

    @Query("SELECT SUM(c.claimAmount) FROM Claims c")
    Integer calculateSumOfClaims();
}
