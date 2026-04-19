package com.electronic.store.dtos;

import java.util.HashSet;
import java.util.Set;

import com.electronic.store.entities.Role;
import com.electronic.store.validate.ImageValidator;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {
	

	private String userId;
	
	@Size(min=3, max=20, message="Invalid Name !")
	private String name;
	
//    @Email(message="Invalid User Email") //@Email annotation may not validate proper email. Hence we use pattern with regular expression
	@Pattern(regexp = "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,6}$",message="Invalid User Name")
    @NotBlank(message="Email is required")
	private String email;

    @NotBlank(message="Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
	private String password;
	
    @Size(min=4,max=6,message="Invalid Gender !!")
	private String gender;

    @NotBlank(message="Invalid About ! !")
	private String about;
    
    //patterns
    //custom validations
	
  @ImageValidator //custom validator
	private String imageName;
  
  private Set<RoleDto> roles=new HashSet<>();

}


/* DTO means Data trasfer object, 
 * Before we are using Entity(User) in controller, service layers,
 * but we should not expose the entity to the controller, since it will represent database table
 * hence to trasfer data from controller service we use dto classess and entity class is only specified to service layer
 * 
 * 
 * */

/* Validations:
 * ===========
 * when we accept data from client it might not be correct in format. we need to validate before performing operations
 * with database. we need to validate the data before save into database
 * To work with Hibernate Bean validation we need to perform follwoing things
 * 1. Add dependency : spring-boot-starter-validation
 * 2.Use annotations to perform bean property validation on fileds of bean like @NotNull, @NotBlank,etc
 * 3.Enable the @Valid annotation(add the @Valid annotation in controller where we are accepting the data from client)
 * 
 * */

