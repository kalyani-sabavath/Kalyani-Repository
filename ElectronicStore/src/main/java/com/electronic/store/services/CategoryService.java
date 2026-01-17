package com.electronic.store.services;

import com.electronic.store.dtos.CategoryDto;
import com.electronic.store.dtos.PageableResponse;

public interface CategoryService {
	
	//create
	CategoryDto createCategory(CategoryDto dto);
	
	//update
	
	CategoryDto updateCategory(CategoryDto dto, String categoryId);
	
	//get single category
	
	CategoryDto getSingleCatgory(String categoryId);
	
	//get All categpries
	
	PageableResponse getAllCategories(int pageNumber, int pageSize, String sortBy, String sortDir);
	
	//delete
	
	void deleteCategory(String categoryId);
	

}
