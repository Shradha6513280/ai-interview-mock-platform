package org.login.backend.Repository;

import java.util.Optional;

import org.login.backend.Entity.Login;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Repositry extends JpaRepository<Login, Integer> {
Optional<Login> findByEmail(String email);
}
//Optional ✅ — Yes, wrapper class, but be more specific:
//
//Wraps the result to avoid null — either contains a value or is empty
//
//<User> ✅ — Close, but more precisely:
//
//The type of object inside the Optional
//If user is found → Optional contains a User object
//If not found → Optional is empty
//
//findBy ⚠️ — Not quite "write SQL query"
//
//It's a Spring keyword that Spring reads to auto-generate the SQL for you
//You don't write SQL — Spring generates SELECT * FROM users WHERE email = ? automatically
//
//Email ⚠️ — Not just "a name"
//
//It must exactly match the field name in your User entity class
//So your User class must have a field private String email;
//If the field doesn't exist, Spring will throw an error at startup
//
//(String email) ⚠️ — Not "field name", this is the parameter / argument
//
//It's the actual value you pass in when calling the method
//Example: findByEmail("john@gmail.com") → "john@gmail.com" is the value Spring plugs into the query
//}
