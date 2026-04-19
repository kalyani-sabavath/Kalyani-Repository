package com.electronic.store;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ElectronicStoreApplicationTests {

	@Test
	void contextLoads() {
		
		System.out.println("Testing our project");
	}

}


/*writing test cases helps verify that a particular piece of logic or functionality in your code works as expected. 
 * Unit tests check if methods return correct results for given inputs and help catch bugs early.
 * 
 * 
 * */


/*The @SpringBootTest annotation in a test class tells Spring Boot to load the full application context for integration testing.
 *  This means it starts the entire Spring container, allowing you to test how different parts of your application work together, 
 *  not just isolated units. It is useful for verifying that your Spring configuration, beans, and dependencies are set up correctly.
 *
 * If you do not use the @SpringBootTest annotation, the Spring Boot application context will not be loaded for your test class. This means:

	•  Beans, components, and configurations managed by Spring will not be available.
	•  Only plain unit tests will run, not integration tests.
	•  You cannot autowire dependencies or test how different parts of your application work together.
	  if you want test userservice methods without using @SpringBootTest,you need to manually create instances of the classes and their dependencies.
	
	•  The test will be faster, but limited to isolated logic without Spring features.
	
	
 * 
 */