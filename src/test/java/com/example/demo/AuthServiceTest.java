package com.example.demo;

import com.example.demo.DTO.RegisterDTO;
import com.example.demo.model.Role;
import com.example.demo.model.Users;
import com.example.demo.repository.UserRepo;
import com.example.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private BCryptPasswordEncoder encoder;

    @Mock
    private UserRepo repository;

    @InjectMocks
    private AuthService authService;

    private RegisterDTO validRegisterDTO;
    private RegisterDTO invalidRoleRegisterDTO;

    @BeforeEach
    void setUp() {
        validRegisterDTO = new RegisterDTO();
        validRegisterDTO.setName("Test User");
        validRegisterDTO.setEmail("test@example.com");
        validRegisterDTO.setPassword("strongpassword123");
        validRegisterDTO.setContact("1234567890");
        validRegisterDTO.setRole("CUSTOMER");
        validRegisterDTO.setAddress("123 Test Street");


        invalidRoleRegisterDTO = new RegisterDTO();
        invalidRoleRegisterDTO.setName("Invalid Role User");
        invalidRoleRegisterDTO.setEmail("invalid@example.com");
        invalidRoleRegisterDTO.setPassword("anotherpassword");
        invalidRoleRegisterDTO.setContact("0987654321");
        invalidRoleRegisterDTO.setRole("UNKNOWN_ROLE");
        invalidRoleRegisterDTO.setAddress("456 Invalid Ave");
    }

    @Test
    @DisplayName("Should successfully add a user with a valid role")
    void addUser_validRole_shouldSaveUser() {

        String encodedPassword = "$2a$10$encodedpasswordhash";
        when(encoder.encode(validRegisterDTO.getPassword())).thenReturn(encodedPassword);
        when(repository.save(any(Users.class))).thenReturn(new Users());


        authService.addUser(validRegisterDTO);


        verify(encoder, times(1)).encode(validRegisterDTO.getPassword());


        verify(repository, times(1)).save(any(Users.class));
        verify(repository, times(1)).save(argThat(user ->
                user.getName().equals(validRegisterDTO.getName()) &&
                        user.getEmail().equals(validRegisterDTO.getEmail()) &&
                        user.getContact().equals(validRegisterDTO.getContact()) &&
                        user.getPassword().equals(encodedPassword) &&
                        user.getAddress().equals(validRegisterDTO.getAddress()) &&
                        user.getRole().equals(Role.CUSTOMER.name())
        ));
    }


    @Test
    @DisplayName("Should not add a user with an invalid role")
    void addUser_invalidRole_shouldNotSaveUser() {
        authService.addUser(invalidRoleRegisterDTO);
        verify(encoder, never()).encode(anyString());
        verify(repository, never()).save(any(Users.class));
    }

    @Test
    @DisplayName("Should handle trimmed role input correctly")
    void addUser_trimmedRole_shouldSaveUser() {

        validRegisterDTO.setRole("  customer  ");
        String encodedPassword = "$2a$10$anotherencodedhash";
        when(encoder.encode(validRegisterDTO.getPassword())).thenReturn(encodedPassword);
        when(repository.save(any(Users.class))).thenReturn(new Users());

        authService.addUser(validRegisterDTO);


        verify(encoder, times(1)).encode(validRegisterDTO.getPassword());
        verify(repository, times(1)).save(argThat(user ->
                user.getRole().equals(Role.CUSTOMER.name())
        ));
    }
}