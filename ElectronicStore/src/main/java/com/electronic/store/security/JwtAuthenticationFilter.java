package com.electronic.store.security;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{
	
	Logger logger=LoggerFactory.getLogger(JwtAuthenticationFilter.class);
	
	@Autowired
	private JwtHelper jwtHelper;
	
	@Autowired
	private UserDetailsService userDetailsService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		//Authentication(is an HTTP header used to pass credentials or tokens that prove the client’s identity or permissions)
		String requestHeader=request.getHeader("Authorization");
		
		
		//header : bearer <token> (Bearer 2174y2375732rtt5724t575)
		//bearer is a type of token that is used in the Authorization header to authenticate HTTP requests.
		//It indicates that the client is presenting a bearer token as a means of authentication.
		
		
		logger.info("Request Header : {}",requestHeader);
		logger.info("response is : {}",response);
		
		String userName=null;
		String token=null;
		
		if(requestHeader!=null && requestHeader.startsWith("Bearer")) {
			//split the header to get the token only
			
			token=requestHeader.substring(7);
			
			try {
				
				 userName = jwtHelper.extractUsername(token);
				
			}catch (IllegalArgumentException e) {
			logger.info("Illegal Argument while fetching the username ! !");
			e.printStackTrace();
			}catch (ExpiredJwtException e) {
				logger.info("Given JWT token is expired ! !");
				e.printStackTrace();
			}catch (MalformedJwtException e) {
				logger.info("Some changes has done in token ! !");
				e.printStackTrace();
			}catch (Exception e) {
				logger.info("Something went wrong ! !");
				e.printStackTrace();
			}
			
		}else {
			logger.info("Invalid Header value : {}",requestHeader);
		}
		
		if(userName!=null && SecurityContextHolder.getContext().getAuthentication()==null) {
			
		//fetch user details for username  from database
			
			UserDetails userDetails = userDetailsService.loadUserByUsername(userName);
			
			Boolean validateToken = this.jwtHelper.validateToken(token, userName);
			
			if(validateToken) {
				//set the authentication
				
				UsernamePasswordAuthenticationToken authentication=
						new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
				
				authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
			
				SecurityContextHolder.getContext().setAuthentication(authentication);
			}
		
		}
		
		filterChain.doFilter(request, response);
	}
	

}

/*	•  HttpServletRequest:
	Represents the incoming HTTP request. It provides methods to access request data such as headers, parameters, body, HTTP method, and session information.
	•  HttpServletResponse:
	Represents the HTTP response that will be sent to the client. You use it to set response headers, status codes, and write the response body.
	•  FilterChain:
	Used in servlet filters to pass the request and response to the next filter or servlet in the chain. Calling filterChain.doFilter(request, response) continues processing; if you don’t call it, the request stops there.
 * 
 * */


/**
 * how the JWT authentication hierarchy works in your Spring Security setup:

	1. Request comes in:
	Every HTTP request(if it is a private Api) passes through the filter chain.(if it is a public api it will not pass through the filter chain as per your configuration it will be directed to the controller directly)
	2. `JwtAuthenticationFilter` (custom filter):
	3. Checks for the Authorization header.
	4. If a JWT token is present and valid, sets authentication in the SecurityContext.
	5. Always calls filterChain.doFilter(request, response) so the request continues.
	6. Spring Security checks authentication:
	7. If authentication is set, the request proceeds to the controller.
	8. If not authenticated (no/invalid token), Spring Security triggers the AuthenticationEntryPoint.
	9. `JwtAuthenticationEntryPoint`:
	10. Handles unauthorized access.
	11. Sets HTTP 401 status and error message in the response.

 * 	•  Request → Filter Chain → JwtAuthenticationFilter → Security Context
	•  If not authenticated → JwtAuthenticationEntryPoint
	•  If authenticated → Controller
 * 
 */
