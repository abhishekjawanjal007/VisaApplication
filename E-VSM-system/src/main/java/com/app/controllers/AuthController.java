package com.app.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.app.model.User;
import com.app.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

	@Autowired
	private UserRepository userRepo;
	
	@GetMapping("/login")
	public String loginPage(Model model) {
		return "login";
	}

	@PostMapping("/do-login")
	public String login(@RequestParam String email, @RequestParam String password, HttpSession session,
			RedirectAttributes redirectAttributes) {
		User user = userRepo.findByEmail(email);
		if (user != null && user.getPassword().equals(password)) {
			session.setAttribute("user", user);

			redirectAttributes.addFlashAttribute("welcome", "Welcome, " + user.getFullName() + "!");

			return "redirect:" + (user.getRole().equals("ADMIN") ? "/admin/dashboard" : "/user/dashboard");
		}

		redirectAttributes.addFlashAttribute("error", "Invalid email or password!");
		return "redirect:/login";
	}

	@GetMapping("/register")
	public String showRegisterForm(Model model) {
		model.addAttribute("user", new User());
		return "register";
	}

	@PostMapping("/register")
	public String register(User user) {
		user.setRole("USER");
		userRepo.save(user);
		return "redirect:/login";
	}
}
