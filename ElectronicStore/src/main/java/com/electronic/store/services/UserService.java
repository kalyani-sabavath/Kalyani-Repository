package com.electronic.store.services;

import java.util.List;
import java.util.Optional;

import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.dtos.UserDto;
import com.electronic.store.entities.User;

public interface UserService {
	
	//createUser
	UserDto createUser(UserDto userdto);
	
	//getSingle by Id User
	
	UserDto getUserById(String userId);
	
	//get user by email
	
	UserDto getUserByEmail(String email);
	
	List<UserDto> searchUser(String keyword);
	
	//get all user
	
	PageableResponse<UserDto> getAllUsers(int pageNumber,int pageSize,String sortBy, String sortDir);
	
	//update
	
	UserDto updateUser(UserDto userDto, String userId);
	
	//delete
	
	void deleteUser(String userId);
	
	//get user by email for login using google
	
	Optional<User> getUserByEmailForGoogle(String email);
	
}
	
	
	