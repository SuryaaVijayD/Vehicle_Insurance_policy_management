package com.example.demo.service;

import com.example.demo.model.Role;
import com.example.demo.model.Users;
import com.example.demo.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
// import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Override
    public void run(String... args) throws Exception {

        Users adminUser = userRepo.findByRole(Role.ADMIN);
        if(adminUser == null){
            Users admin = new Users();
            String adminEmail = "suryaa@admin.com";
            String password = "suryaa123";
            admin.setName("Suryaa D");
            admin.setEmail(adminEmail);
            admin.setAddress("T-nagar,Chennai");
            admin.setContact("6380596461");
            admin.setPassword(encoder.encode(password));
            admin.setRole(Role.ADMIN);
            userRepo.save(admin);
            System.out.println("Admin Created in database!!!");
        } else{
            System.out.println("Admin user already Exist!");
        }
    }
}
