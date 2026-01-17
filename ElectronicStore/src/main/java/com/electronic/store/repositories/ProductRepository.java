package com.electronic.store.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.dtos.ProductDto;
import com.electronic.store.entities.Category;
import com.electronic.store.entities.Product;

public interface ProductRepository extends JpaRepository<Product, String>{
	
	
	//custom finder methods
	
	//search by subtile
	
	Page<Product> findByTitleContaining(String subTitle,Pageable pageable);
	
	//search by live
	
	Page<Product> findByLiveTrue(Pageable pageable);
	
	//other methods if required(Custom finder methods, query methods)
	
	Page<Product> findByCategory(Category category, Pageable pageable);
	

}
