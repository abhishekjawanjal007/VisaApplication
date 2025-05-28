package com.app.controllers;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.app.model.Admin;
import com.app.model.User;
import com.app.model.VisaApplication;
import com.app.model.VisaApplication.ApplicationStatus;
import com.app.report.VisaApplicationPdfExporter;
import com.app.repository.AdminRepo;
import com.app.repository.UserRepository;
import com.app.repository.VisaApplicationRepository;

import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private VisaApplicationRepository visaRepo;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private AdminRepo adminRepo;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@GetMapping("/register")
	public String showRegisterForm(Model model) {
		model.addAttribute("admin", new Admin());
		return "admin/register";
	}


	@PostMapping("/register")
	public String register(Admin admin) {
	    admin.setPassword(passwordEncoder.encode(admin.getPassword()));
	    admin.setRole("ROLE_ADMIN"); // ✅ Important
	    adminRepo.save(admin);
	    return "redirect:/admin/login";
	}
	
	@GetMapping("/login")
	public String loginPage(@RequestParam(value = "error", required = false) String error,
	                        Model model) {
	    if (error != null) {
	        model.addAttribute("error", "Invalid username or password.");
	    }
	    return "admin/login";
	}


	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		List<VisaApplication> apps = visaRepo.findAll();
		model.addAttribute("applications", apps);
		return "admin/dashboard";
	}

	@GetMapping("/approve/{id}")
	public String approve(@PathVariable Long id) {
	    VisaApplication app = visaRepo.findById(id).orElse(null);
	    if (app != null) {
	        app.setStatus(ApplicationStatus.APPROVED);
	        app.setProcessingDate(LocalDateTime.now());
	        app.setDecisionDate(LocalDateTime.now());
	        visaRepo.save(app);
	    }
	    return "redirect:/admin/dashboard";
	}

	@GetMapping("/reject/{id}")
	public String reject(@PathVariable Long id) {
	    VisaApplication app = visaRepo.findById(id).orElse(null);
	    if (app != null) {
	        app.setStatus(ApplicationStatus.REJECTED);
	        app.setProcessingDate(LocalDateTime.now());
	        app.setDecisionDate(LocalDateTime.now());
	        visaRepo.save(app);
	    }
	    return "redirect:/admin/dashboard";
	}

	@GetMapping("/delete/{id}")
	public String delete(@PathVariable Long id) {
	    visaRepo.deleteById(id);
	    return "redirect:/admin/dashboard";
	}
	
	@GetMapping("/users")
	public String viewUsers(Model model) {
	    List<User> users = userRepository.findAll();
	    model.addAttribute("users", users);
	    return "admin/admin-users";
	}
	
	// changes 
	
	@GetMapping("/deleteUserById/{id}")
	public String deleteUserById(@PathVariable Long id, RedirectAttributes redirectAttributes) {
	    userRepository.deleteById(id);
	    redirectAttributes.addFlashAttribute("success", "User deleted successfully!");
	    return "redirect:/admin/users";
	}
	
	@GetMapping("/export-pdf")
	public void exportToPDF(HttpServletResponse response) throws IOException {
	    response.setContentType("application/pdf");
	    response.setHeader("Content-Disposition", "attachment; filename=visa_applications.pdf");

	    List<VisaApplication> list = visaRepo.findAll();
	    VisaApplicationPdfExporter exporter = new VisaApplicationPdfExporter(list);
	    exporter.export(response);
	}


}
