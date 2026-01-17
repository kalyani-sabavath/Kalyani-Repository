package com.electronic.store.services;

import com.electronic.store.dtos.AddItemToCartRequest;
import com.electronic.store.dtos.CartDto;

public interface CartService {
	
	
	//add Items to cart
	//Case1 : cart for the user is not available : we will create the cart and add the items
	//Case2 : cart available add the items to cart
	
	CartDto addItemToCart(String userId, AddItemToCartRequest request);
	
	//remove Items from cart
	
	void removeItemFromCart(String userId, int CartItem);
	
	//remove all items form cart
	
	void clearCart(String userId);
	
	CartDto getCartByUser(String userId);

}
