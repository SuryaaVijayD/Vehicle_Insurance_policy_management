package com.example.demo.controller;

import com.example.demo.DTO.UpdateDTO;
import com.example.demo.model.Users;
import com.example.demo.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UsersService service;

    @GetMapping("/update-user")
    public String getUpdatePage(Model model){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication != null && authentication.isAuthenticated()){
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails) {
                String email = ((UserDetails) principal).getUsername();
                Users existingUserDetails = service.getUserByEmail(email);
                model.addAttribute("userRole",existingUserDetails.getRole());
                model.addAttribute("name",existingUserDetails.getName());

                if (existingUserDetails != null) {
                    UpdateDTO updateDTO = new UpdateDTO();
                    updateDTO.setId(existingUserDetails.getId());
                    updateDTO.setName(existingUserDetails.getName());
                    updateDTO.setAddress(existingUserDetails.getAddress());
                    updateDTO.setContact(existingUserDetails.getContact());

                    model.addAttribute("updateUser", updateDTO);
                } else {
                    System.err.println("Authenticated user with email " + email + " not found in database.");
                    model.addAttribute("errorMessage", "Error: User details not found.");
                    model.addAttribute("updateUser", new UpdateDTO());
                }
            } else {
                model.addAttribute("errorMessage", "Cannot retrieve user details.");
                model.addAttribute("updateUser", new UpdateDTO());
            }
        } else {
            return "redirect:/signin";
        }
        return "profile";
    }

    @PostMapping("/update-user")
    public String updateUser(@ModelAttribute("updateUser") UpdateDTO userDetail,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null || !authentication.isAuthenticated()){
            return "redirect:/signin";
        }

        String loggedInUserEmail = ((UserDetails) authentication.getPrincipal()).getUsername();
        Users actualLoggedInUser = service.getUserByEmail(loggedInUserEmail);

        if (actualLoggedInUser == null || !actualLoggedInUser.getId().equals(userDetail.getId())) {
            System.err.println("SECURITY ALERT: User " + loggedInUserEmail +
                    " (ID: " + (actualLoggedInUser != null ? actualLoggedInUser.getId() : "N/A") + ")" +
                    " attempted to update profile for ID: " + userDetail.getId());
            redirectAttributes.addFlashAttribute("errorMessage", "Security violation: You can only update your own profile.");
            return "redirect:/user/update-user";
        }

        try {
            service.updateUser(userDetail, actualLoggedInUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
            return "redirect:/user/update-user";
        } catch (RuntimeException e) { // Catch the RuntimeException from your service
            System.err.println("Error updating user: " + e.getMessage());
            model.addAttribute("errorMessage", "Error updating profile: " + e.getMessage());
            model.addAttribute("updateUser", userDetail);
            return "profile";
        }
    }

    @GetMapping("/getAll")
    @ResponseBody
    public List<Users> getAllUsers()
    {
        List<Users> users = service.getAll();
      return users;
    }
}