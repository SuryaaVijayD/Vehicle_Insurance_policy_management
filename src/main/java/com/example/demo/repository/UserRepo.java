package com.example.demo.repository;

import com.example.demo.model.Role;
import com.example.demo.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface UserRepo extends JpaRepository<Users,Integer> {
    Users findByEmail(String email);
    List<Users> findAll();
    Optional<Users> findById(Integer id);
    Users findByRole(Role role);
}
