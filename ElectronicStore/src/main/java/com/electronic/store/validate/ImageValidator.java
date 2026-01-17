package com.electronic.store.validate;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ElementType.FIELD, ElementType.PARAMETER}) //where to use annotation
@Retention(RetentionPolicy.RUNTIME) //HOW LONG this annotation should be available
@Documented  //it makes your annotation appear in Javadoc
@Constraint(validatedBy = ImageNameValidator.class) //It tells which class contains the validation logic.
public @interface ImageValidator {
	
	//error message
	String message() default "Invalid Message Name ! !";
	
    //represents group of constarint
	Class<?>[] groups() default { };

	//additional information about annotation
	Class<? extends Payload>[] payload() default { };

}
