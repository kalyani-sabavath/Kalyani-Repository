package com.electronic.store.services.impl;

import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.electronic.store.dtos.AddItemToCartRequest;
import com.electronic.store.dtos.CartDto;
import com.electronic.store.entities.Cart;
import com.electronic.store.entities.CartItem;
import com.electronic.store.entities.Product;
import com.electronic.store.entities.User;
import com.electronic.store.exceptions.BadApiRequestException;
import com.electronic.store.exceptions.ResourceNotFoundException;
import com.electronic.store.repositories.CartItemRepository;
import com.electronic.store.repositories.CartRepository;
import com.electronic.store.repositories.ProductRepository;
import com.electronic.store.repositories.UserRepository;
import com.electronic.store.services.CartService;

@Service
public class CartServiceImpl implements CartService{
	
	@Autowired
	private ProductRepository productRepo;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private CartRepository cartRepo;
	
	@Autowired
	private ModelMapper mapper;
	
	@Autowired
	private CartItemRepository cartItemRepo;

	@Override
	public CartDto addItemToCart(String userId, AddItemToCartRequest request) {
		
		int quantity=request.getQuantity();
		String productId=request.getProductId();
		
		//fetch the product from db
		
		Product product = productRepo.findById(productId).orElseThrow(()-> new ResourceNotFoundException("Product is not found with Id : " +productId));
		
		//fetch the user from db
		
		User user = userRepo.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user is not found with Id : " +userId));
		
		//find cart by user
		
		if(quantity<=0) {
			throw new BadApiRequestException("Requested quantity is not valid ! !");
		}
		
		Cart cart=null;
		
		try {
			cart =cartRepo.findByUser(user).get();
			
		}catch(NoSuchElementException ex) {
			cart = new Cart();
			cart.setCartId(UUID.randomUUID().toString());
			cart.setCreatedAt(new Date());
		}
		
		//perform cart operations
		
		//if cart item already present, then update the quantity of cart item
		
		List<CartItem> items=cart.getCartItem();
		
	   AtomicReference<Boolean> updated =new AtomicReference<Boolean>(false); //use thisto update variables under lamda expression
		
		 items = items.stream().map(item->{
			
			if(item.getProduct().getProductId().equals(productId)) {
				//item already present in cart
				
				item.setQuantity(quantity);
				item.setTotalPrice(quantity*product.getDiscountedPrice());
				updated.set(true);
			}
			
			return item;
			
		}).collect(Collectors.toList());
		
		cart.setCartItem(items);
		
		//create cart items
		
		if(!updated.get()) {
		
		CartItem cartItem = CartItem.builder().product(product).quantity(quantity).totalPrice(quantity*product.getDiscountedPrice()).cart(cart).build();
		
		cart.getCartItem().add(cartItem);
		
		}
		
		cart.setUser(user);
		Cart upadtedCart=cartRepo.save(cart);
		
		return mapper.map(upadtedCart, CartDto.class);
	}

	@Override
	public void removeItemFromCart(String userId, int cartItem) {
  
		CartItem item = cartItemRepo.findById(cartItem).orElseThrow(()-> new ResourceNotFoundException("cart Item is not found ! !"));
		
		cartItemRepo.delete(item);
		
	}

	@Override
	public void clearCart(String userId) {
		
		User user = userRepo.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user is not found with Id : " +userId));
		Cart cart = cartRepo.findByUser(user).orElseThrow(()-> new ResourceNotFoundException("cart of given user is not found"));
		cart.getCartItem().clear();
		cartRepo.save(cart);
	}

	@Override
	public CartDto getCartByUser(String userId) {
		User user = userRepo.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user is not found with Id : " +userId));
		Cart cart = cartRepo.findByUser(user).orElseThrow(()-> new ResourceNotFoundException("cart of given user is not found"));
		return mapper.map(cart, CartDto.class);
	}

}
