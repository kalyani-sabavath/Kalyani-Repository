package com.electronic.store.services.impl;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.electronic.store.dtos.CreateOrderRequest;
import com.electronic.store.dtos.OrderDto;
import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.entities.Cart;
import com.electronic.store.entities.CartItem;
import com.electronic.store.entities.Order;
import com.electronic.store.entities.OrderItem;
import com.electronic.store.entities.User;
import com.electronic.store.exceptions.BadApiRequestException;
import com.electronic.store.exceptions.ResourceNotFoundException;
import com.electronic.store.helper.Helper;
import com.electronic.store.repositories.CartRepository;
import com.electronic.store.repositories.OrderItemRepository;
import com.electronic.store.repositories.OrderRepository;
import com.electronic.store.repositories.UserRepository;
import com.electronic.store.services.OrderService;

@Service
public class OrderServiceImpl implements OrderService{
	
	@Autowired
	private OrderRepository orderRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private OrderItemRepository orderItemRepository;
	
	@Autowired
	private CartRepository cartRepository;
	
	@Autowired
	private ModelMapper mapper;


	@Override
	public OrderDto createOrder(CreateOrderRequest request) {
		
		String cartId = request.getCartId();
		
		String userId = request.getUserId();		
		//fetch user
		
		User user = userRepository.findById(userId).orElseThrow(()-> new ResourceNotFoundException("User is not found with given Id ! !"));
		
		Cart cart = cartRepository.findById(cartId).orElseThrow(()-> new ResourceNotFoundException("Cart with given id not found on server ! !"));
		
	   List<CartItem> cartItems = cart.getCartItem();
	   
	   if(cartItems.size()<=0) {
		   throw new BadApiRequestException("Invalid number of items in cart  ! !");
	   }
	   
	   //other validation checks
	   
	   //create order
	   
	   System.out.println("orderStatus is :" +request.getOrderStatus());
	   System.out.println("billingAddress is : " +request.getBillingAddress());
	   
	   Order order=Order.builder()
            .orderId(UUID.randomUUID().toString())
            .billingName(request.getBillingName())
            .billingAddress(request.getBillingAddress())
            .orderedDate(new Date())
            .deliveredDate(null)
            .paymentStatus(request.getPaymentStatus())
            .orderStatus(request.getOrderStatus())
            .user(user)
            .build();
	   
	   //order items and amount
	   
	  //create orderItem
	   
	   AtomicReference<Integer> orderAmount=new AtomicReference<Integer>(0);
	   
		List<OrderItem> orderItems = cartItems.stream().map(cartItem->{
			
			//convert cart item to order item
			
			OrderItem orderItem = OrderItem.builder()
			.quantity(cartItem.getQuantity())
			.product(cartItem.getProduct())
			.totalPrice(cartItem.getQuantity() * cartItem.getProduct().getDiscountedPrice())
			.order(order)
			.build();
			
			orderAmount.set(orderAmount.get() + orderItem.getTotalPrice());
			
			return orderItem;
			
		}).collect(Collectors.toList());
		
		
		order.setOrderItems(orderItems);
		order.setOrderAmount(orderAmount.get());	
		
		cart.getCartItem().clear();
		cartRepository.save(cart);
		
		Order savedOrder = orderRepository.save(order);
		
		
		return mapper.map(savedOrder, OrderDto.class);
	}

	@Override
	public void removeOrder(String orderId) {
		
		Order order = orderRepository.findById(orderId).orElseThrow(()->new ResourceNotFoundException("Order is not found with given Id ! !"));
		orderRepository.delete(order);
		
	}

	@Override
	public List<OrderDto> getOrdersOfUser(String userId) {
		
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User is not found with given id ! !"));
		List<Order> orders = orderRepository.findByUser(user);
		
		System.out.println("orders are : " +orders);
		
	    List<OrderDto> orderDtoList = orders.stream().map(order->mapper.map(order, OrderDto.class)).collect(Collectors.toList());
		
		return orderDtoList;
	}

	@Override
	public PageableResponse<OrderDto> getAllOrders(int pageNumber, int pageSize, String sortBy, String sortDir) {
		
		Sort sort=(sortDir.equalsIgnoreCase("desc"))?(Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
		
		Pageable pageable=PageRequest.of(pageNumber, pageSize, sort);
	
		Page<Order> page = orderRepository.findAll(pageable);
		
		PageableResponse<OrderDto> pageableResponse = Helper.getPageableResponse(page, OrderDto.class);
		
		return pageableResponse;
	}

}
