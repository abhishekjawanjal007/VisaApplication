package com.app.service;

import com.app.model.Admin;
import com.app.model.User;

public interface AdminService {

	void save(Admin admin);

	User findByEmail(String email);
}
