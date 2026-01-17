package com.electronic.store.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.electronic.store.dtos.ApiResponseMessage;
import com.electronic.store.dtos.CategoryDto;
import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.dtos.ProductDto;
import com.electronic.store.services.CategoryService;
import com.electronic.store.services.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/categories")
public class CategoryController {
	
	@Autowired
	private CategoryService categoryService;
	
	@Autowired
	private ProductService productService;
	
	
	//create 
	@PostMapping
	public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryDto categoryDto){
		
		CategoryDto categoryDto1 = categoryService.createCategory(categoryDto);
		
		return new ResponseEntity(categoryDto1,HttpStatus.CREATED);
	}
	
	//update
	
	@PutMapping("/{categoryId}")
	public ResponseEntity<CategoryDto> updateCategory(
			@Valid @RequestBody CategoryDto categoryDto,
			@PathVariable("categoryId") String categoryid	
			){
		
		CategoryDto updateCategoryDto = categoryService.updateCategory(categoryDto, categoryid);
		
		return new ResponseEntity(updateCategoryDto,HttpStatus.OK);
	}
	
	//delete
	
	@DeleteMapping("/{categoryId}")
	public ResponseEntity<ApiResponseMessage> deleteCategory(@PathVariable("categoryId") String categoryid){
		
		
		categoryService.deleteCategory(categoryid);
		
		ApiResponseMessage response = ApiResponseMessage.builder().message("Category deleted successfully ! !").status(HttpStatus.OK).success(true).build();
		return new ResponseEntity(response,HttpStatus.OK);
	}
	
	//get All categories
	
	@GetMapping
	public ResponseEntity<PageableResponse<CategoryDto>> getAllCategories(
			
			@RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
			@RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
			@RequestParam(value="sortBy",defaultValue = "title",required = false) String sortBy,
			@RequestParam(value="sortDir",defaultValue = "asc",required = false) String sortDir
			
			){
		
		PageableResponse allCategories = categoryService.getAllCategories(pageNumber, pageSize, sortBy, sortDir);
		
		return new ResponseEntity(allCategories,HttpStatus.OK);
		
	}
	
	@GetMapping("/{categoryId}")
	public ResponseEntity<CategoryDto> getSingleCategory(@PathVariable("categoryId") String categoryid){
		
		CategoryDto singleCatgory = categoryService.getSingleCatgory(categoryid);
		
		return new ResponseEntity(singleCatgory,HttpStatus.OK);
	}
	
	//create product with Category
	@PostMapping("/{categoryId}/products")
	public ResponseEntity<ProductDto> createProductWithCategory(@PathVariable String categoryId,
			
			@RequestBody ProductDto productDto
			){
		
		ProductDto productWithCategory = productService.createProductWithCategory(productDto, categoryId);
		return new ResponseEntity(productWithCategory,HttpStatus.CREATED);
	}
	
	//update product with category
	@PutMapping("/{categoryId}/products/{productId}")
	public ResponseEntity<ProductDto> updateProductWithCategory(@PathVariable String categoryId,@PathVariable String productId){
		
		ProductDto updateProductWithCategory = productService.updateProductWithCategory(productId, categoryId);
		return new ResponseEntity(updateProductWithCategory,HttpStatus.OK);
	 }
	
	
	//get all products by categories
	
    @GetMapping("/{categoryId}/products")
	public ResponseEntity<PageableResponse<ProductDto>> getAllProductsWithCategory(@PathVariable String categoryId,
			
			@RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
			@RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
			@RequestParam(value="sortBy",defaultValue = "title",required = false) String sortBy,
			@RequestParam(value="sortDir",defaultValue = "asc",required = false) String sortDir
			
			){
		
		PageableResponse<ProductDto> productByCategory = productService.getProductByCategory(categoryId, pageNumber, pageSize, sortBy, sortDir);
		
		return new ResponseEntity(productByCategory,HttpStatus.OK);
	}
	
	

}
