package com.example.demo.repository;

import com.example.demo.model.Renewal;
import com.example.demo.model.RenewalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RenewalRepo extends JpaRepository<Renewal, Long> {
    List<Renewal> findAllByRenewalStatus(RenewalStatus status);
}