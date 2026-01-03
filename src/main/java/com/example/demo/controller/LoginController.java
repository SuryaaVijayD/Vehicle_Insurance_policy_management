package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class LoginController {

    @GetMapping("/signin")
    public String redirect(Principal principal, @RequestParam(value = "error", required = false) String error, Model model){
        if(principal!=null){
            System.out.println(principal);
            return "redirect:/";
        }
        if (error != null) {
            model.addAttribute("loginError", true);
        }
        return "signin";
    }

}
