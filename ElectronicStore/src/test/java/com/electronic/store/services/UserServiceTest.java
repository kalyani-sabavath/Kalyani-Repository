package com.electronic.store.services;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.electronic.store.dtos.UserDto;
import com.electronic.store.entities.Role;
import com.electronic.store.entities.User;
import com.electronic.store.repositories.RoleRepository;
import com.electronic.store.repositories.UserRepository;


@SpringBootTest //used to load the full context and all the beans and enable annotation for testing
public class UserServiceTest {
	
	@MockitoBean //fake object will be created and available in spring context
	private UserRepository userRepository;
	
	@MockitoBean
	private RoleRepository roleRepository;
	
	@Autowired //real object will be autowired from spring context
	private UserService userService;
	
	@Autowired
	private ModelMapper mapper;
	
	private User user;
	private Role role;
	
   
	
	@BeforeEach
	public void init() {
		
		role=Role.builder().roleId("abc").roleName("NORMAL").build();
		
		 user=User.builder().name("elon").email("elon@gmail.com").about("alon is talented")
		.password("elon123").gender("male").roles(Set.of(role)).imageName("abc.png").build();
	}
	
	@Test
	public void createUserTest() {
		
		//when save method called for userRepository with any user object then return the user object
		Mockito.when(userRepository.save(Mockito.any())).thenReturn(user);
		Mockito.when(roleRepository.findById(Mockito.any())).thenReturn(Optional.of(role));
		
		UserDto createdUser=userService.createUser(mapper.map(user, UserDto.class));
		System.out.println("user name is : " + createdUser.getName());
		
		Assertions.assertNotNull(createdUser);
		
	}
	
	
	
	

}
