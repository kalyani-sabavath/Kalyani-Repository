package com.electronic.store;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.electronic.store.entities.Role;
import com.electronic.store.repositories.RoleRepository;

@SpringBootApplication
public class ElectronicStoreApplication implements CommandLineRunner {
	
//	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private RoleRepository roleRepository;
	
	@Value("${admin.role.id}")
	private String role_admin_id;
	
	@Value("${normal.role.id}")
	private String role_normal_id;

	public static void main(String[] args) {
		SpringApplication.run(ElectronicStoreApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {	
//	  System.out.println(passwordEncoder.encode("abcd"));
		
		//add roles: ADMIN, NORMAL
		try {
		Role adminRole = Role.builder().roleId(role_admin_id).roleName("ROLE_ADMIN").build();
		Role normalRole = Role.builder().roleId(role_normal_id).roleName("ROLE_NORMAL").build();
		
		roleRepository.save(adminRole);
		roleRepository.save(normalRole);
		
		}catch(Exception e) {
			e.printStackTrace();
		}
		
	}

}


/* we are following layered architecture, that means controller layer->servivce layer->repository layer(data layer)
 * 
 * 
 * 
 */