package com.app.controllers;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.app.model.User;
import com.app.model.VisaApplication;
import com.app.repository.VisaApplicationRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {
    @Autowired
    private VisaApplicationRepository visaRepo;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session, RedirectAttributes redirectAttrs) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttrs.addFlashAttribute("error", "Please login to continue.");
            return "redirect:/"; // or login page
        }
        List<VisaApplication> list = visaRepo.findByUser(user);
        model.addAttribute("userName", user.getFullName());
        model.addAttribute("applications", list);
        return "user/dashboard";
    }
    
    @GetMapping("/apply")
    public String applyForm(Model model, HttpSession session, RedirectAttributes redirectAttrs) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttrs.addFlashAttribute("error", "Please login to continue.");
            return "redirect:/";
        }
        model.addAttribute("visaApplication", new VisaApplication());
        return "user/apply";
    }
    
    @PostMapping("/apply")
    public String applySubmit(@ModelAttribute VisaApplication visaApp, HttpSession session, RedirectAttributes redirectAttrs) {
        User user = (User) session.getAttribute("user");
        
        // Check if user is null
        if (user == null) {
            redirectAttrs.addFlashAttribute("error", "Session expired. Please login again.");
            return "redirect:/";
        }
        
        // Check if user has an ID (is persisted)
        if (user.getId() == null) {
            redirectAttrs.addFlashAttribute("error", "Invalid user session. Please login again.");
            return "redirect:/";
        }
        
        try {
            visaApp.setUser(user); 
            
            // Option 2: Keep original passport number, handle uniqueness differently
            // You could add a separate unique application ID field instead
            visaRepo.save(visaApp);
            redirectAttrs.addFlashAttribute("msg", "Application submitted successfully.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Error submitting application. Please try again.");
            return "redirect:/user/apply";
        }
        
        return "redirect:/user/dashboard";
    }
    
    @GetMapping("/edit/{id}")
    public String editApplication(@PathVariable Long id, Model model, HttpSession session,
            RedirectAttributes redirectAttrs) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttrs.addFlashAttribute("error", "Please login to continue.");
            return "redirect:/";
        }
        
        VisaApplication visaApp = visaRepo.findById(id).orElse(null);
        if (visaApp == null || visaApp.getUser() == null || !visaApp.getUser().getId().equals(user.getId())) {
            redirectAttrs.addFlashAttribute("error", "Invalid access.");
            return "redirect:/user/dashboard";
        }
        model.addAttribute("visaApplication", visaApp);
        return "user/edit";
    }
    
    @PostMapping("/update")
    public String updateApplication(@ModelAttribute VisaApplication visaApp, HttpSession session,
            RedirectAttributes redirectAttrs) {
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            redirectAttrs.addFlashAttribute("error", "Session expired. Please login again.");
            return "redirect:/";
        }
        
        VisaApplication existing = visaRepo.findById(visaApp.getId()).orElse(null);
        if (existing != null && existing.getUser() != null && existing.getUser().getId().equals(user.getId())) {
            // Copy all fields from the form to the existing entity
            existing.setFullName(visaApp.getFullName());
            existing.setDateOfBirth(visaApp.getDateOfBirth());
            existing.setGender(visaApp.getGender());
            existing.setNationality(visaApp.getNationality());
            existing.setPassportNumber(visaApp.getPassportNumber());
            existing.setPassportIssueDate(visaApp.getPassportIssueDate());
            existing.setPassportExpiryDate(visaApp.getPassportExpiryDate());
            existing.setVisaType(visaApp.getVisaType());
            existing.setPlannedArrival(visaApp.getPlannedArrival());
            existing.setPlannedDeparture(visaApp.getPlannedDeparture());
            existing.setEmail(visaApp.getEmail());
            existing.setPhone(visaApp.getPhone());
            existing.setPurpose(visaApp.getPurpose());
            // Keep the original user reference
            existing.setUser(user);
           
            visaRepo.save(existing);
            redirectAttrs.addFlashAttribute("msg", "Application updated successfully.");
        } else {
            redirectAttrs.addFlashAttribute("error", "Unauthorized update attempt.");
        }
        return "redirect:/user/dashboard";
    }
    
    @GetMapping("/delete/{id}")
    public String deleteApplication(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttrs) {
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            redirectAttrs.addFlashAttribute("error", "Please login to continue.");
            return "redirect:/";
        }
        
        VisaApplication visaApp = visaRepo.findById(id).orElse(null);
        if (visaApp != null && visaApp.getUser() != null && visaApp.getUser().getId().equals(user.getId())) {
            visaRepo.deleteById(id);
            redirectAttrs.addFlashAttribute("msg", "Application deleted successfully.");
        } else {
            redirectAttrs.addFlashAttribute("error", "Unauthorized delete attempt.");
        }
        return "redirect:/user/dashboard";
    }
    

}