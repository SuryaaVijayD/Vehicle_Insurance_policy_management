package com.example.demo.controller;

import com.example.demo.DTO.RegisterDTO;
import com.example.demo.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
// import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

// import java.util.List;
// import java.util.stream.Collectors;

@Controller
public class RegisterController {

    @Autowired
    AuthService service;

    @GetMapping("/signup")
    public String getRegisterPage(Model model){
        model.addAttribute("user",new RegisterDTO());
        return "signup";
    }

    @PostMapping("/signup")
    public String registerPage(@Valid @ModelAttribute("user") RegisterDTO details, BindingResult result, Model model){
        service.addUser(details);
        return "signin";
    }
}
