package org.login.backend.service;

import java.util.Optional;

import org.login.backend.Entity.Login;
import org.login.backend.Repository.Repositry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
@Autowired
private Repositry repo;
public String loogin(String email,String password) {
	Optional<Login>login=repo.findByEmail(email);
	if(login.isPresent() && login.get().getPassword().equals(password)) {
		return "login successful";
	}
	return "invalid Credentials";
	
}
}
