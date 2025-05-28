package com.app.service;

import java.util.List;

import com.app.model.User;
import com.app.model.VisaApplication;

public interface VisaApplicationService {
	
	void save(VisaApplication app);

	List<VisaApplication> findByUser(User user);

	List<VisaApplication> findAll();
}