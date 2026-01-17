package com.electronic.store.entities;

import java.util.Date;
import java.util.List;

import com.electronic.store.dtos.CartDto;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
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
@Entity
@Table(name="cart_item")
public class CartItem {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int cartItemId;
	
	@OneToOne
	@JoinColumn(name="product_id")
	private Product product;
	
	private int quantity;
	
	private int totalPrice;
	
	//mapping to cart
	
	@ManyToOne(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="cart_id")
	private Cart cart;
	


}

/* cart - one user has one card
 * product - one application has many cards -(stand alone cards)
 * cart item - products which added as part of cart, which user has which products and its qauntity
 * that is why we require cart item external table to manage Cart Module
 * 
 * user will have one cart, and one cart has many cart items(each item in cart called card items) and a product which 
 * is there in cart called cart item other wise it is stand alone product,
 * 
 * */
