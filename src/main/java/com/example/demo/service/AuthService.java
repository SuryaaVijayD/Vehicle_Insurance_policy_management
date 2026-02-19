package com.example.demo.service;

import com.example.demo.DTO.RegisterDTO;
import com.example.demo.model.Role;
import com.example.demo.model.Users;
import com.example.demo.repository.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    BCryptPasswordEncoder encoder;

    @Autowired
    UserRepo repository;


    @Transactional
    public void addUser(RegisterDTO payload){
        Users user = new Users();
        user.setName(payload.getName());
        user.setEmail(payload.getEmail());
        user.setContact(payload.getContact());
        user.setRole(Role.CUSTOMER);
        user.setPassword(encoder.encode(payload.getPassword()));
        user.setAddress(payload.getAddress());
        repository.save(user);
    }


}
