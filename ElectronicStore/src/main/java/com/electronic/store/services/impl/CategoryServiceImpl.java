package com.electronic.store.services.impl;

import java.util.UUID;


import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.electronic.store.dtos.CategoryDto;
import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.entities.Category;
import com.electronic.store.exceptions.ResourceNotFoundException;
import com.electronic.store.helper.Helper;
import com.electronic.store.repositories.CategoryRespository;
import com.electronic.store.services.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService{
	
	@Autowired
	private CategoryRespository categoryRepository;
	
	@Autowired
	private ModelMapper mapper;

	@Override
	public CategoryDto createCategory(CategoryDto categoryDto) {
		
		String categoryId = UUID.randomUUID().toString();
		
		Category category = mapper.map(categoryDto, Category.class);
		
		category.setCategoryId(categoryId);
		
		Category savedCategory = categoryRepository.save(category);
		
		return mapper.map(savedCategory,CategoryDto.class);
	}

	@Override
	public CategoryDto updateCategory(CategoryDto dto, String categoryId) {
		
		 Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category is not found wih id " +categoryId));
		 
		 category.setTitle(dto.getTitle());
		 category.setDescription(dto.getDescription());
		 category.setCoverImage(dto.getCoverImage());
		 
		 Category updatedCategory = categoryRepository.save(category);
		 
		
		return mapper.map(updatedCategory, CategoryDto.class);
	}

	@Override
	public CategoryDto getSingleCatgory(String categoryId) {
		Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category is not found wih id " +categoryId));
		return mapper.map(category, CategoryDto.class);
	}

	@Override
	public PageableResponse getAllCategories(int pageNumber, int pageSize, String sortBy, String sortDir) {
		
		Sort sort=sortBy.equalsIgnoreCase("desc")?Sort.by(sortBy).descending():Sort.by(sortBy).ascending();
		
		Pageable pageable =PageRequest.of(pageNumber, pageSize, sort);
		
		Page<Category> page = categoryRepository.findAll(pageable);
		
		PageableResponse<CategoryDto> pageableResponse = Helper.getPageableResponse(page, CategoryDto.class)	;	
		return pageableResponse;
	}

	@Override
	public void deleteCategory(String categoryId) {
		
		Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category is not found wih id " +categoryId));
		categoryRepository.delete(category);
	}

}
