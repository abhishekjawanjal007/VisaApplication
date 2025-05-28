package com.app.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class SecurityConfig {

    @Autowired
    private AdminDetailsService adminDetailsService;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(adminDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
            .authorizeHttpRequests(auth -> auth
            		
            		// Permit paths from AuthController
                .requestMatchers("/login", "/do-login", "/register", "/css/**", "/js/**").permitAll()
                
             // Permit paths from UserController
                
                .requestMatchers("/user/**").permitAll()
                
                .requestMatchers("/", "/admin/register", "/admin/login", "/css/**", "/js/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
            	    .loginPage("/admin/login") 
            	    .loginProcessingUrl("/login") 
            	    .defaultSuccessUrl("/admin/dashboard", true)
            	    .failureUrl("/admin/login?error=true")
            	)
            .logout()
            .logoutUrl("/admin/logout")  // Custom logout URL
            .logoutSuccessUrl("/")       // Redirect after logout
            .invalidateHttpSession(true)
            .clearAuthentication(true)
            .permitAll();
        
        return http.build();
    }
}
