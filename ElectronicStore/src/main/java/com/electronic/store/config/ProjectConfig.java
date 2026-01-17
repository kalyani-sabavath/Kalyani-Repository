package com.electronic.store.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProjectConfig {
	
	@Bean
	public ModelMapper mapper() {
		
		return new ModelMapper();
		
	}
	

}

/* ModelMapper is used to convert one object to another object(map one object into another object)
 * to work with ModelMapper we need to add ModelMapper dependency in pom.xm
 * modelMapper has map method which takes source and destination objects , which is repsonsible for the conversion
 *
 * 
 * 
 * 
 */