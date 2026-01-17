package com.electronic.store.exceptions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.electronic.store.dtos.ApiResponseMessage;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	Logger logger=LoggerFactory.getLogger(GlobalExceptionHandler.class);
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponseMessage> resourceNotFoundExceptionHandler(ResourceNotFoundException ex){
		
		logger.info("Exception handler Invoked ! !");
		
		ApiResponseMessage responseMessage = ApiResponseMessage.builder().message(ex.getMessage()).status(HttpStatus.NOT_FOUND).success(false).build();
		return new ResponseEntity(responseMessage,HttpStatus.NOT_FOUND);
		
	}
	
	//handling Exception of validation Api
	/**MethodArgumentNotValidException is a Spring Boot validation exception.
   It is thrown automatically by Spring when request data validation fails @NotBlank etc.
	that is why we are handling this class when exception thrown*/
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String,Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex){
		
		List<ObjectError> allErrors = ex.getBindingResult().getAllErrors();
		Map<String,Object> response=new HashMap<>();
		
		allErrors.stream().forEach(objectError->{
			
			
			String message = objectError.getDefaultMessage();
			 String field=  ((FieldError) objectError).getField(); 
			 response.put(field, message);	 
		});
		
		return new ResponseEntity(response,HttpStatus.BAD_REQUEST);
		
	}
	
	//handle bad api exception request
	
	@ExceptionHandler(BadApiRequestException.class)
	public ResponseEntity<ApiResponseMessage> badApiRequestExceptionHandler(BadApiRequestException ex){
		
		logger.info("Exception handler Invoked ! !");
		
		ApiResponseMessage responseMessage = ApiResponseMessage.builder().message(ex.getMessage()).status(HttpStatus.BAD_REQUEST).success(false).build();
		return new ResponseEntity(responseMessage,HttpStatus.BAD_REQUEST);
		
	}
	

}
