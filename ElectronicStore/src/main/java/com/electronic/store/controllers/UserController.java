package com.electronic.store.controllers;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpResponse;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.electronic.store.dtos.ApiResponseMessage;
import com.electronic.store.dtos.ImageResponse;
import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.dtos.UserDto;
import com.electronic.store.services.FileService;
import com.electronic.store.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
@Tag(name = "User Controller", description = "Rest Api's related to perform user operations ! !")  //Tag is used to perform controller level customization in swagger documentation
public class UserController {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private FileService fileService;
	
	@Value("${user.profile.image.path}")
	private String imageUploadPath;

	
	//create
	@PostMapping
	public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto){
		
		UserDto userDto1 = userService.createUser(userDto);
		return new ResponseEntity<>(userDto1,HttpStatus.CREATED);
		
	}
	
	//update
	
	@PutMapping("/{userId}")
	public ResponseEntity<UserDto> updateUser(@PathVariable("userId") String userId,
			
			@Valid @RequestBody UserDto userDto
			){
		
		UserDto updatedUserDto = userService.updateUser(userDto, userId);
		return new ResponseEntity<>(updatedUserDto,HttpStatus.OK);
		
	}
	
	//delete
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{userId}")
	public ResponseEntity<ApiResponseMessage> deleteUser(@PathVariable String userId){
		
		userService.deleteUser(userId);
		ApiResponseMessage apiResponseMessage = ApiResponseMessage.builder().message("User Deleted successfully !!").success(true).status(HttpStatus.OK).build();
		return new ResponseEntity<>(apiResponseMessage,HttpStatus.OK);
		
	}
	
	//get user by id
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/{userId}")
	//operation is used to perform method level customization in swagger documentation
	@Operation(
		    summary = "Get user by ID",
		    description = "Returns a single user by their unique ID"
		)
	//ApiResponses is used to customize the responses for a particular method in swagger documentation
	@ApiResponses({
	    @ApiResponse(responseCode = "200", description = "User found"),
	    @ApiResponse(responseCode = "404", description = "User not found")
	})
	//parameter is used to customize the parameters in swagger documentation
	public ResponseEntity<UserDto> getUserById( @Parameter(description = "ID of the user to retrieve")  @PathVariable String userId){
		
		return new ResponseEntity<>(userService.getUserById(userId),HttpStatus.OK);
		
	}
	
	//get all users
//	@PreAuthorize("hasRole('NORMAL')")
	@GetMapping
	public ResponseEntity<PageableResponse<UserDto>> getAllUsers(
			
			@RequestParam(value="pageNumber",defaultValue = "0" ,required=false) int pageNumber ,
			@RequestParam(value="pageSize",defaultValue = "10",required=false) int pageSize,
			
			@RequestParam(value="sortBy",defaultValue = "name" ,required=false) String sortBy ,
			@RequestParam(value="sortDir",defaultValue = "asc",required=false) String sortDir
		
			
			){
		return new ResponseEntity<>(userService.getAllUsers(pageNumber,pageSize,sortBy,sortDir),HttpStatus.OK);
	}
	
	//get user by email
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/email/{emailId}")
	public ResponseEntity<UserDto> getUserByEmail(@PathVariable String emailId){
		
		return new ResponseEntity<>(userService.getUserByEmail(emailId),HttpStatus.OK);
		
	}
	
	//search user
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/search/{keywords}")
	public ResponseEntity<List<UserDto>> searchuser(@PathVariable String keywords){
		
		return new ResponseEntity<>(userService.searchUser(keywords),HttpStatus.OK);
		
	}
	
	//upload image
	@PreAuthorize("hasRole('ADMIN')") //only admin can upload user image
	@PostMapping("/image/{userId}")
	public ResponseEntity<ImageResponse> uploadUserImage(@RequestParam("userImage") MultipartFile image, @PathVariable String userId) throws IOException{
		
		String imageName = fileService.uploadFile(image, imageUploadPath);
		
		ImageResponse imageResponse = ImageResponse.builder().imageName(imageName).message("Image Uploaded successfully !!").status(HttpStatus.OK).success(true).build();
		
		
		UserDto user = userService.getUserById(userId);
		
		user.setImageName(imageName);
		
		userService.updateUser(user, userId);
		
		
		return new ResponseEntity(imageResponse,HttpStatus.CREATED);
		
	}
	
	//server image
	
	@GetMapping("/image/{userId}")
	public void serveImage(@PathVariable String userId, HttpServletResponse response) throws IOException {
		
		UserDto user = userService.getUserById(userId);
		String imageName = user.getImageName();
		InputStream resource = fileService.getResource( imageUploadPath,imageName);
		
		response.setContentType(MediaType.IMAGE_JPEG_VALUE);
		StreamUtils.copy(resource, response.getOutputStream());
		
		//to write the response to client we need HttpServletResponse object
		
	}

}

/*Pagination: Pagination is the process of dividing large datasets into smaller pages to improve performance and user experience.
 * By using pagination we can controle the data show to the client
 * =========
 * for this we need pageNumber and pageSize. when we give pageSize spring will organize the data based on size in each pages
 * based on page number it will show to the cilent how many records are there in that particular page number
 * Sort: Sorting will sort the results based on field
 * 
 * */
