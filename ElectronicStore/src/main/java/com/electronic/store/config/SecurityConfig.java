package com.electronic.store.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import com.electronic.store.security.JwtAuthenticationEntryPoint;
import com.electronic.store.security.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity(prePostEnabled = true) //to enable method level security to secure specific methods based on roles/permissions using annotations like @PreAuthorize and @PostAuthorize.
public class SecurityConfig {
	
	@Autowired
	private UserDetailsService userDetailsService;
	
	@Autowired
	private JwtAuthenticationEntryPoint autghenticationEntryPoint;
	
	@Autowired
	private JwtAuthenticationFilter authenticationFilter;
	
	/*Springfox does not work with Spring Boot 3+ (and 4+) 
	 * instaed we can use springdoc-openapi to generate swagger documentation for spring boot applications.
	 * springdoc-openapi is actively maintained and fully compatible with Spring Boot 3+ and 4+, which is why it works without issues.
	 * */
	
	private final String[] PUBLIC_URLS= {
			  "/swagger-ui/**",
			    "/swagger-resources/**",
			    "/webjars/**",
			    "/v3/api-docs/**",
			    "/v2/api-docs/**",
			    "/swagger-ui.html"
	};
	
	//java based configuration in form based authentication
	
	//UserDetailsService is an interface provided by Spring Security to retrieve user-related data.
	//with the help of this interface we can load user-specific data in our application.
	 
//	@Bean
//	public UserDetailsService userDetailsService() {
		
		//UserDetails is an interface that provides core user information.
		
		//this is in-memory user authentication(we are storing user details in memory)
		//but in real time application we store user details in database
		
//		UserDetails admin = User.builder()
//		.username("Kalyani")
//		.password(passwordEncoder().encode("kalyani123"))
//		.roles("ADMIN")
//		.build();
//		
//		UserDetails normal = User.builder()
//		.username("Munna")
//		.password(passwordEncoder().encode("munna123"))
//		.roles("NORMAL")
//		.build();
//		
//		return new InMemoryUserDetailsManager(admin,normal);
//	}
	
	
	/*DaoAuthenticationProvider to handle authentication logic (verifying username and password using a UserDetailsService and PasswordEncoder). 
	 * This provider is responsible for how authentication is performed, but not for configuring which URLs require authentication, 
	 * how login/logout is handled,or what happens after login.
	 * with the help of SecurityFilterChain we can configure these things.\
	•  Which URLs require authentication
	•  How form login is presented and processed
	•  What happens on login success/failure
	•  How logout is handled
	 * 
	 * */
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		
		//SecurityFilterChain is used to configure autherization rules for Http requests
		//default configuration for spring specurity will be there in SpringBootWebSecurityConfiguration(ServletWebSecurityAutoConfiguration in latest version) class
		//SecurityFilterChainConfiguration by default provides all apis are protected and form based authentication and basic authentication is enabled by default.
		
		//Form-based authentication configuration
//		http.authorizeHttpRequests(auth -> auth
//	            .anyRequest().authenticated()
//		        ).
//		formLogin(form -> form
//	            .loginPage("/login.html")
//	            .loginProcessingUrl("/process-login")
//	            .defaultSuccessUrl("/dashboard")
//	            .failureUrl("/error")
//	        )
//	        .logout(logout -> logout
//	            .logoutUrl("/logout")
//	        );
		
		//basic authentication configuration
		
		//Basic authentication sends the username and password with every HTTP request using the Authorization header
		
//		http
//         .csrf((csrf->csrf.disable())
//         .cors(cors->cors.disable()).disable() 
//        .authorizeHttpRequests(auth -> auth
//            .anyRequest().authenticated()
//        )
//        .httpBasic(); // No arguments here
		
		//Jwt authentication configuration
		
		http
	     .csrf(csrf->csrf.disable())
//	     .cors(cors->cors.disable())
	    .authorizeHttpRequests(auth -> auth
	        .requestMatchers("/auth/login").permitAll()
	        .requestMatchers(PUBLIC_URLS).permitAll()
//	        .requestMatchers(HttpMethod.DELETE, "/users/**").hasRole("ADMIN")
	        .anyRequest().authenticated()
	    )
	    .exceptionHandling(exception -> exception
	        .authenticationEntryPoint(autghenticationEntryPoint)
	    )
	    .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
	    
	   http.addFilterBefore(authenticationFilter,  UsernamePasswordAuthenticationFilter.class);
		return http.build();
		
	}
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration builder) throws Exception {
		return builder.getAuthenticationManager();
	}
	
	//PasswordEncoder is an interface provided by Spring Security to perform password encoding and decoding.
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	//DaoAuthenticationProvider is an implementation of AuthenticationProvider that retrieves user details from a UserDetailsService.
	/*DaoAuthenticationProvider is a Spring Security component that authenticates users using a UserDetailsService and a PasswordEncoder. 
	 * It retrieves user details (like username, password, roles) from your data source (database, in-memory, etc.) 
	 * and checks the provided password against the stored (encoded) password.
	 * 
	 * */
	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider daoAuthenticationProvider=new DaoAuthenticationProvider(userDetailsService);
		daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
		return daoAuthenticationProvider;	
	}
	
	//CORS configuration
	
	/*you only need a CORS configuration if your frontend (e.g., React, Angular) is running on a different origin and needs to call your backend APIs.
      For Swagger UI to work locally, no extra CORS setup is required.
     *you do not need a custom CORS configuration specifically for springdoc-openapi or Swagger UI.
      Springdoc’s endpoints (like /swagger-ui/** and /v3/api-docs/**) work out of the box with Spring Boot’s default CORS settings.
	 * gloabl CORS configuration is needed when your frontend application (running on a different origin) needs to access your backend APIs.
	 * */
	
	@Bean
	public FilterRegistrationBean corseFilter() {
		
		UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();
		CorsConfiguration configuration=new CorsConfiguration();
		configuration.setAllowCredentials(true);
//		configuration.setAllowedOrigins(java.util.List.of("http://localhost:3000","http://localhost:4200"));
		configuration.addAllowedOriginPattern("*");
		configuration.addAllowedHeader("Authorization");
		configuration.addAllowedHeader("Content-Type");
		configuration.addAllowedHeader("Accept");
		configuration.addAllowedMethod(HttpMethod.GET);
		configuration.addAllowedMethod(HttpMethod.POST);
		configuration.addAllowedMethod(HttpMethod.PUT);
		configuration.addAllowedMethod(HttpMethod.DELETE);
		configuration.addAllowedMethod(HttpMethod.OPTIONS);
		configuration.setMaxAge(3600L);
		
		
		
		source.registerCorsConfiguration("/**",configuration);
		
		FilterRegistrationBean registrationBean=new FilterRegistrationBean(new CorsFilter(source));
		registrationBean.setOrder(-5);
		return registrationBean;
	}

}

/* UserDetailService is provides the user information nneded for authentication.
 * How it works:
 * 1.InMemoryUserDetailsManager is an implementation of UserDetailsService. When Spring Security needs to authenticate a user 
 * (e.g., during form login), it calls the loadUserByUsername method on the configured UserDetailsService bean.
 * 2.When a login request is made, Spring Security calls loadUserByUsername(username) on this bean.
 * 3.InMemoryUserDetailsManager looks up the user in its in-memory store and returns a UserDetails object.
 * 4.It checks the provided username against the in-memory user store.
 * 5.If a matching user is found, it returns the corresponding UserDetails object containing user information (username, password, roles).
 * 
 * 
 * Without UserDetailsService, Spring Security would not know how to fetch user credentials for authentication.
 * 
 * */
