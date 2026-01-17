package com.electronic.store.services;

import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.dtos.ProductDto;

public interface ProductService {
	
	//create
	
	ProductDto createProduct(ProductDto productDto);
	
	//create product with category
	
	ProductDto createProductWithCategory(ProductDto productDto,String categoryId);

	
	//update
	
	ProductDto updateProduct(ProductDto productDto, String productId);
	
	//update category of prodduct
	
	ProductDto updateProductWithCategory(String productId,String CategoryId);
	
	//delete
	
	void deleteProduct(String productId);
	
	//get single
	
	ProductDto getSingleProduct(String productId);
	
	//get all
	
	PageableResponse<ProductDto> getAllProducts(int pageNumber, int pageSize, String sortBy, String sortDir);
	
	//get all : live
	
	PageableResponse<ProductDto> getAllProductsLive(int pageNumber, int pageSize, String sortBy, String sortDir);
	
	//search product(get by word containing title)
	
	PageableResponse<ProductDto> searchByTitle(String subTitle,int pageNumber, int pageSize, String sortBy, String sortDir);
	
	//get productBy category
	
	PageableResponse<ProductDto> getProductByCategory(String categoryId,int pageNumber, int pageSize, String sortBy, String sortDir);
	

}
