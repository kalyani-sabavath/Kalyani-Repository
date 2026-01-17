package com.electronic.store.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.electronic.store.dtos.AddItemToCartRequest;
import com.electronic.store.dtos.ApiResponseMessage;
import com.electronic.store.dtos.CartDto;
import com.electronic.store.services.CartService;

@RestController
@RequestMapping("/carts")
public class CartController {
	
	@Autowired
	private CartService cartService;
	
	//add items to cart
	
	@PostMapping("/{userId}")
	public ResponseEntity<CartDto> addItemToCart(@RequestBody AddItemToCartRequest request, @PathVariable String userId){
		
		CartDto cartDto = cartService.addItemToCart(userId, request);
		
		return new ResponseEntity(cartDto,HttpStatus.CREATED);
		
	}
	
	//remove items from cart
	
	@DeleteMapping("/{userId}/items/{cartItemId}")
	public ResponseEntity<ApiResponseMessage> removeItemsFromCart(@PathVariable String userId, @PathVariable int cartItemId){
		
		cartService.removeItemFromCart(userId, cartItemId);
		
		ApiResponseMessage apiResponseMessage = ApiResponseMessage.builder().message("Item is removed ! !")
		                            .status(HttpStatus.OK)
		                            .success(true).build();
		
		return new ResponseEntity(apiResponseMessage,HttpStatus.OK);
	}
	
	@DeleteMapping("/{userId}")
	public ResponseEntity<ApiResponseMessage> clearCart(@PathVariable String userId){
		
              cartService.clearCart(userId);
		
		ApiResponseMessage apiResponseMessage = ApiResponseMessage.builder().message("Now cart is empty ! !")
		                            .status(HttpStatus.OK)
		                            .success(true).build();
		
		return new ResponseEntity(apiResponseMessage,HttpStatus.OK);	
	}
	
	@GetMapping("/{userId}")
	public ResponseEntity<CartDto> getCartByUser(@PathVariable String userId){
		
		CartDto cartDto = cartService.getCartByUser(userId);
		
		return new ResponseEntity(cartDto,HttpStatus.CREATED);
		
	}
	

}
