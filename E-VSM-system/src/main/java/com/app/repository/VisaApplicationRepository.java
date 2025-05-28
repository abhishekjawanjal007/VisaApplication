package com.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.model.User;
import com.app.model.VisaApplication;

public interface VisaApplicationRepository extends JpaRepository<VisaApplication, Long> {
	
	List<VisaApplication> findByUser(User user);
}