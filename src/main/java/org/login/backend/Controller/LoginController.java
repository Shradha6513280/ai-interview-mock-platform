package org.login.backend.Controller;

import org.login.backend.Entity.Login;
import org.login.backend.Repository.Repositry;
import org.login.backend.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "http://localhost:3000") 
public class LoginController {
@Autowired
private LoginService service;
@Autowired
 private Repositry repo;


@PostMapping("/save")
public String saveData(@RequestBody Login login) {
	repo.save(login);  //repo → is your LoginRepository which is connected to the database				save() → is a free method from JpaRepository					login → is the box that has email and password inside it					You are saying to repo:"Hey repo, take this box which has email and password, and save it into the database"
	return "data inserted";
}

@PostMapping("/login")
public String loogin(@RequestBody Login login) {
	
	return  service.loogin(login.getEmail(),login.getPassword());
	
}


}

//Imagine you are filling a login form on a website:
//You type:
//
//Email: john@gmail.com
//Password: 1234
//
//You click Submit → this data travels to backend as JSON:
//json{
//    "email": "john@gmail.com",
//    "password": "1234"
//}
//
//Login login — The Container
//This JSON arrives at your Controller. But Spring can't work with raw JSON directly. It needs somewhere to store this data.
//So Login class is just a box with two slots:
//javapublic class Login {
//    private String email;     // slot 1
//    private String password;  // slot 2
//}
//Spring automatically fills this box:
//
//slot 1 → john@gmail.com
//slot 2 → 1234
//
//Now login variable is holding your data safely.
//
//service.login(login.getEmail(), login.getPassword())
//Now you have data in the box. You need to check if this email and password exist in the database.
//But Controller's job is NOT to check the database. That's Service's job.
//So you take data OUT of the box and hand it to Service:
//
//login.getEmail() → take email out → "john@gmail.com"
//login.getPassword() → take password out → "1234"
//Hand both to service.login() → Service goes and checks DB




//JpaRepository gives you many free methods:
//
//save() → insert or update into DB
//findById() → find by id
//findAll() → get all records
//deleteById() → delete by id