package com.electronic.store.controllers;

import java.io.IOException;
import java.security.Principal;
import java.util.Collections;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.electronic.store.dtos.JwtRequest;
import com.electronic.store.dtos.JwtResponse;
import com.electronic.store.dtos.UserDto;
import com.electronic.store.entities.User;
import com.electronic.store.exceptions.BadApiRequestException;
import com.electronic.store.security.JwtHelper;
import com.electronic.store.services.UserService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;



@RestController
@RequestMapping("/auth")
public class AuthController {
	
	@Autowired
	private UserDetailsService userDetailService;
	
	@Autowired
	private ModelMapper mapper;

	
	//authentication manager is used to authenticate the user credentials(valid user or not)
	@Autowired 
	private AuthenticationManager authenticationManager;
	@Autowired
	private UserService userService;
	
	@Autowired
	private JwtHelper jwtHelper;
	
	@Value("${google.client.id}")
	private String googleClientId;
	@Value("${user.new.password}")
	private String newPassword;
	
	Logger logger = LoggerFactory.getLogger(AuthController.class);
	
	
	@PostMapping("/login")
	public ResponseEntity<JwtResponse> loginApi(@RequestBody JwtRequest jwtRequest){
		
		this.doAuthenticate(jwtRequest.getEmail(), jwtRequest.getPassword());
		
		//create token
		
		UserDetails userDetails = userDetailService.loadUserByUsername(jwtRequest.getEmail());
		
		String token = jwtHelper.generateToken(userDetails.getUsername());
		
		JwtResponse jwtResponse = JwtResponse.builder()
		            .jwtToken(token)
		            .user(mapper.map(userDetails, UserDto.class)).build();
		
		return new ResponseEntity<JwtResponse>(jwtResponse, HttpStatus.OK);
		
	}
	
	
	
	private void doAuthenticate(String email, String password) {
		
		//usernamepasswordauthenticationtoken is a class used to create an authentication 
		
		UsernamePasswordAuthenticationToken authenticate = new UsernamePasswordAuthenticationToken(email, password);
		
		try {
			authenticationManager.authenticate(authenticate);
		}catch (BadCredentialsException	 e) {
			
			throw new BadApiRequestException("Invalid Username or Password !!");
			
		}
		
	}



	@GetMapping("/current-user")
	public ResponseEntity<UserDto> getCurrentUser(Principal principal) {
		
		//principlal object contains the currently authenticated user's information.
		
		String userName = principal.getName();
		
		UserDetails user = userDetailService.loadUserByUsername(userName);

		return new ResponseEntity<UserDto>(mapper.map(user, UserDto.class), HttpStatus.OK);
	}
	
	//login with Google
	
	/***
	
	@PostMapping("/google")
	public ResponseEntity<JwtResponse> loginWithGoogle(@RequestBody Map<String, Object> googleData) throws IOException{
		
		//get id token from google data(request)
		String idToken= (String) googleData.get("idToken");
		
		//to connect with google server we need nethttptransport and jsonfactory
		NetHttpTransport netHttpTransport = new NetHttpTransport();
		JacksonFactory jsonFactory = JacksonFactory.getDefaultInstance();
		//verify idtoken given by google
		
		GoogleIdTokenVerifier.Builder googleIdTokeVerifier = new GoogleIdTokenVerifier.Builder(netHttpTransport, jsonFactory).setAudience(Collections.singleton(googleClientId));
		
		GoogleIdToken googleIdToken=GoogleIdToken.parse(googleIdTokeVerifier.getJsonFactory(), idToken);
		
		//if the user is valid google will give payload(user information)
		
		GoogleIdToken.Payload payload = googleIdToken.getPayload();
		
		logger.info("Payload: {}", payload);
		
		String email = payload.getEmail();
		UserDto userDto = null;
		
		User user = userService.getUserByEmailForGoogle(email).orElse(null);
		
		if(user==null) {
			//user is new user, create new user
			
		user=	this.saveUserFromGoogle(email, googleData.get("name").toString(), googleData.get("photourl").toString());;
		}
		//then create a jwt token for the user and send it to client, clint will use this token for further to access protected Api's
		ResponseEntity<JwtResponse> jwtResponseResponseEntity=this.loginApi(JwtRequest.builder().email(user.getEmail()).password(newPassword).build());
		return jwtResponseResponseEntity;
		
	}
	
	***/



	private User saveUserFromGoogle(String email, String name, String photoUrl) {
		
		UserDto userDto=UserDto.builder()
				.name(name)
				.email(email)
				.password(newPassword)
				.imageName(photoUrl)
				.about("Google User")
				.build();
		
		UserDto newuserDto= userService.createUser(userDto);
		
		return this.mapper.map(newuserDto, User.class);
	}

}
