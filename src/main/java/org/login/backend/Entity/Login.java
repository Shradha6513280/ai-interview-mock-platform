package org.login.backend.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;


@Entity
@Data// generate getters setters tostring hashcode 
public class Login {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
private int id;
private String email;
private String password;

}
