package com.electronic.store.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.dtos.UserDto;
import com.electronic.store.entities.Role;
import com.electronic.store.entities.User;
import com.electronic.store.exceptions.ResourceNotFoundException;
import com.electronic.store.helper.Helper;
import com.electronic.store.repositories.RoleRepository;
import com.electronic.store.repositories.UserRepository;
import com.electronic.store.services.UserService;

@Service
public class UserServiceImpl implements UserService {
	
	Logger logger=LoggerFactory.getLogger(UserServiceImpl.class);

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private ModelMapper mapper;
	
	@Value("${user.profile.image.path}")
	private String imagePath;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Value("${normal.role.id}")
	private String normalRoleId;
	
	@Autowired
	private RoleRepository roleRepository;

	@Override
	public UserDto createUser(UserDto userDto) {

		// dto to entity conversion
		User user = dtoToEntity(userDto);

		String id = UUID.randomUUID().toString();
		user.setUserId(id);
		
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		
     Role role = roleRepository.findById(normalRoleId).orElseThrow(()->new ResourceNotFoundException("Role not found with id :"+normalRoleId));
     if (user.getRoles() == null) {
         user.setRoles(new HashSet<>());
         logger.info("Roles is : {}", user.getRoles());
     }
        user.getRoles().add(role);
		User createdUser = userRepository.save(user);

		// entity to dto conversion

		UserDto CreatedUserDto = entityToDto(createdUser);

		return CreatedUserDto;
	}

	@Override
	public UserDto getUserById(String userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user is not found with Id : " + userId));
		return entityToDto(user);
	}

	@Override
	public PageableResponse<UserDto> getAllUsers(int pageNumber,int pageSize,String sortBy,String sortDir) {
		
		//by default it start from 0 page number
		
		Sort sort=sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending(): Sort.by(sortBy).ascending() ;
		
		Pageable pageable=PageRequest.of(pageNumber, pageSize,sort);
		Page<User> page = userRepository.findAll(pageable);
//		List<User> users = page.getContent();
//		List<UserDto> dtoList = users.stream().map(user -> entityToDto(user)).collect(Collectors.toList());
//		
//		PageableResponse<UserDto> response=new PageableResponse();
//		response.setContent(dtoList);
//		response.setPageNumber(page.getNumber());
//		response.setPagesize(page.getSize());
//		response.setTotalElements(page.getTotalElements());
//		response.setTotalPages(page.getTotalPages());
//		response.setLastPage(page.isLast());
		
	PageableResponse<UserDto> pageableResponse = Helper.getPageableResponse(page, UserDto.class);
		
		return pageableResponse;
	}

	@Override
	public UserDto updateUser(UserDto userDto, String userId) {

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user is not found with Id : " + userId));

		user.setName(userDto.getName());
		user.setAbout(userDto.getAbout());
		user.setGender(userDto.getGender());
		user.setPassword(userDto.getPassword());
		user.setImageName(userDto.getImageName());
		
		User updatedUser = userRepository.save(user);

		return entityToDto(updatedUser);
	}

	@Override
	public void deleteUser(String userId)  {

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user is not found with Id : " + userId));
		
		//delete image in the path along with the user
		String imageName = user.getImageName();
		
		//images/users/abc.png
		String  fullPath=imagePath+imageName;
	
		
		try {
			Path path=Paths.get(fullPath);
			Files.delete(path);
		} catch (NoSuchFileException e) {
			logger.info("user image is not found in the folder");
			e.printStackTrace();
		}catch(IOException e) {
			e.printStackTrace();
		}
		
		userRepository.delete(user);
	}

	@Override
	public UserDto getUserByEmail(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("user is not found with email : " + email));
		return entityToDto(user);
	}

	@Override
	public List<UserDto> searchUser(String keyword) {
		List<User> userList = userRepository.findByNameContaining(keyword);
		List<UserDto> userDtoList = userList.stream().map(user -> entityToDto(user)).collect(Collectors.toList());
		return userDtoList;
	}

	private UserDto entityToDto(User user) {

//		UserDto userDto = UserDto.builder().userId(user.getUserId()).name(user.getName()).email(user.getEmail())
//				.password(user.getPassword()).about(user.getAbout()).gender(user.getGender())
//				.imageName(user.getImageName()).build();
		
		//using model mapper we can skip all above steps for conversion

		return mapper.map(user, UserDto.class);
	}

	private User dtoToEntity(UserDto userDto) {

//		User user = User.builder().userId(userDto.getUserId()).name(userDto.getName()).email(userDto.getEmail())
//				.password(userDto.getPassword()).about(userDto.getAbout()).gender(userDto.getGender())
//				.imageName(userDto.getImageName()).build();
		
		//using model mapper we can skip all above steps for conversion

		return mapper.map(userDto, User.class);
		
	}

	@Override
	public Optional<User> getUserByEmailForGoogle(String email) {
	
		return userRepository.findByEmail(email);
	}

}


