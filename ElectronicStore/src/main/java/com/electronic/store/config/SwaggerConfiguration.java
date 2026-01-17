package com.electronic.store.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfiguration {
	
	/*we are using springdoc-openapi library to generate swagger documentation instaed of springfox-swagger since it is not 
	 * compatible with spring boot latest versions(after 2.6.x)
	 * OpenAPI is used to customize the swagger documentation
	 * 
	 * */
	
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Electronic Store API")
                .version("1.0.0")
                .description("API documentation for Electronic Store"))
            //below login is used to add security scheme globally to all the APIs(means with help of this login we are telling swagger that all the APIs are secured and need bearer token to access them)
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes("bearerAuth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }

}
