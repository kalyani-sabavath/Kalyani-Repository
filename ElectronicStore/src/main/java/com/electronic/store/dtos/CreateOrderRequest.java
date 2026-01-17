package com.electronic.store.dtos;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {
	
	@NotBlank(message="Cart id is required ! !")
	private String cartId;
	
	@NotBlank(message="User Id is required ! !")
	private String userId;
	
	private String orderStatus="PENDING";
	
	private String paymentStatus="NOTPAID";
	
	@NotBlank(message = "Address is required ! !")
	private String billingAddress;
	
	@NotBlank(message="Phone number is required ! !")
	private String billingPhone;
	
	@NotBlank(message = "Billi name is reuired ! !")
	private String billingName;
	


}
