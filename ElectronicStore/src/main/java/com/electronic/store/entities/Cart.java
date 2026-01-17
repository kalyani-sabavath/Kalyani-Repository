package com.electronic.store.entities;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.modelmapper.internal.bytebuddy.agent.builder.AgentBuilder.PoolStrategy.Eager;

import com.electronic.store.dtos.CartDto;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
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
@Table(name="cart")
public class Cart {
	
	@Id
	private String cartId;
	
	private Date createdAt;
	
	@OneToOne
	private User user;
	
	//mapping to cart items
	
	@OneToMany(mappedBy = "cart",cascade= CascadeType.ALL, fetch = FetchType.EAGER,orphanRemoval = true)
	private List<CartItem> cartItem=new ArrayList<>();
	

}


/*orphan removal means when we remove items from cart it will remove the items from database as well
 * orphanRemoval = true means that when a child entity is removed from its parent’s collection, Hibernate automatically 
 * deletes that child entity from the database. It is used when the child’s lifecycle is 
 * completely dependent on the parent.
 * 
 */