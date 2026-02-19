package com.example.demo.service;

import com.example.demo.model.Users;
import com.example.demo.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
// import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Service
public class FetchUserService {

    @Autowired
    private UserRepo repository;


    public List<Users> getAllUsers(){
        return repository.findAll();
    }

    public Users getUserByEmail(String email){
        Users user = repository.findByEmail(email);
        if(user == null){
            System.out.println("User not found");
            return new Users();
        }
        return user;
    }

}
