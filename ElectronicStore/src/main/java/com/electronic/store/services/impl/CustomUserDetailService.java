package com.electronic.store.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.electronic.store.entities.User;
import com.electronic.store.repositories.UserRepository;

@Service
public class CustomUserDetailService implements UserDetailsService {
	
	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		//load user from database by username(email)
		
		User user = userRepository.findByEmail(username).orElseThrow(()->new UsernameNotFoundException("User not found with this email"+username));
//		System.out.println("user details is fetched by email is :" +user);
		
	     return user;
	}

}
