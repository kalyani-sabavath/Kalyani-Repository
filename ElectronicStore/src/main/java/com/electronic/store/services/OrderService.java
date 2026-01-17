package com.electronic.store.services;

import java.util.List;

import com.electronic.store.dtos.CreateOrderRequest;
import com.electronic.store.dtos.OrderDto;
import com.electronic.store.dtos.PageableResponse;

public interface OrderService {
	
	//create order
	
	OrderDto createOrder(CreateOrderRequest request);
	
	//remove order
	
	void removeOrder(String orderId);
	
	//get orders of user
	
	List<OrderDto> getOrdersOfUser(String userId);
	
	//get All orders
	
	PageableResponse<OrderDto> getAllOrders(int pageNumber, int pageSize, String sortBy, String sortDir);
	
	//other methods(logic) related to user

}
