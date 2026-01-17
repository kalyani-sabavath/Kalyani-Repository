package com.electronic.store.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.electronic.store.entities.User;

public interface UserRepository extends JpaRepository<User,String>{
	
	//custom Finder methods
	
	Optional<User> findByEmail(String email);
	
	Optional<User> findByEmailAndPassword(String email, String password);
	
	List<User> findByNameContaining(String keyword);

}
