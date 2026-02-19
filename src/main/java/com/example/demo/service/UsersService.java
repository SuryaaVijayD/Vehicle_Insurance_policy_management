package com.example.demo.service;

import com.example.demo.DTO.UpdateDTO;
import com.example.demo.model.Users;
import com.example.demo.repository.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsersService {

    @Autowired
    UserRepo repository;

    public Users getUserByEmail(String email) {
        return repository.findByEmail(email);
    }

    public Optional<Users> getUsersById(Integer id){
        return repository.findById(id);
    }

    @Transactional
    public void updateUser(UpdateDTO updatedUserDto, Integer actualUser){
        Optional<Users> userOptional = repository.findById(actualUser);

        if (userOptional.isPresent()) {
            Users userToUpdate = userOptional.get();
            if (updatedUserDto.getName() != null && !updatedUserDto.getName().isBlank()) {
                userToUpdate.setName(updatedUserDto.getName());
            }
            if (updatedUserDto.getContact() != null && !updatedUserDto.getContact().isBlank()) {
                userToUpdate.setContact(updatedUserDto.getContact());
            }
            if (updatedUserDto.getAddress() != null && !updatedUserDto.getAddress().isBlank()) {
                userToUpdate.setAddress(updatedUserDto.getAddress());
            }

            repository.save(userToUpdate);
        } else {
            throw new RuntimeException("User with ID " + actualUser + " not found for update.");
        }
    }

    public List<Users> getAll()
    {
        return repository.findAll();
    }
}