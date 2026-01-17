package com.electronic.store.services.impl;

import java.util.Date;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.dtos.ProductDto;
import com.electronic.store.entities.Category;
import com.electronic.store.entities.Product;
import com.electronic.store.exceptions.ResourceNotFoundException;
import com.electronic.store.helper.Helper;
import com.electronic.store.repositories.CategoryRespository;
import com.electronic.store.repositories.ProductRepository;

import com.electronic.store.services.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ModelMapper mapper;
	
	@Autowired
	private CategoryRespository categpryRepo;

	@Override
	public ProductDto createProduct(ProductDto productDto) {

		Product product = mapper.map(productDto, Product.class);
		
		String id = UUID.randomUUID().toString();
		
		product.setProductId(id);
		
		product.setAddeddate(new Date());

		Product savedProduct = productRepository.save(product);

		return mapper.map(savedProduct, ProductDto.class);
	}
	
	@Override
	public ProductDto createProductWithCategory(ProductDto productDto, String categoryId) {
		
		Category category = categpryRepo.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category not found with given id : " +categoryId));
		
	Product product = mapper.map(productDto, Product.class);
		
		String id = UUID.randomUUID().toString();
		
		product.setProductId(id);
		
		product.setAddeddate(new Date());
		product.setCategory(category);

		Product savedProduct = productRepository.save(product);

		return mapper.map(savedProduct, ProductDto.class);
	}
	
	

	@Override
	public ProductDto updateProduct(ProductDto productDto, String productId) {

		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with Id : " + productId));

		product.setTitle(productDto.getTitle());

		product.setDescription(product.getDescription());
		product.setPrice(productDto.getPrice());
		product.setDiscountedPrice(productDto.getDiscountedPrice());
		product.setQuantity(productDto.getQuantity());
		product.setLive(productDto.isLive());
		product.setStock(productDto.isStock());
		product.setProductImage(productDto.getProductImage());

		Product updatedProduct = productRepository.save(product);

		return mapper.map(updatedProduct, ProductDto.class);
	}
	
	@Override
	public ProductDto updateProductWithCategory(String productId, String CategoryId) {
		
		Product product = productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product not found with Id: " +productId));
		Category category = categpryRepo.findById(CategoryId).orElseThrow(()->new ResourceNotFoundException("Category not found with Id: " +CategoryId));
		product.setCategory(category);
		Product updatedProduct = productRepository.save(product);
		return mapper.map(updatedProduct, ProductDto.class);
	}

	@Override
	public void deleteProduct(String productId) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with Id : " + productId));
		productRepository.delete(product);

	}

	@Override
	public ProductDto getSingleProduct(String productId) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with Id : " + productId));

		return mapper.map(product, ProductDto.class);
	}

	@Override
	public PageableResponse<ProductDto> getAllProducts(int pageNumber, int pageSize, String sortBy, String sortDir) {

		Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
		Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
		Page<Product> page = productRepository.findAll(pageable);

		PageableResponse<ProductDto> pageableResponse = Helper.getPageableResponse(page, ProductDto.class);

		return pageableResponse;
	}

	@Override
	public PageableResponse<ProductDto> getAllProductsLive(int pageNumber, int pageSize, String sortBy,
			String sortDir) {

		Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
		Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
		Page<Product> page = productRepository.findByLiveTrue(pageable);

		PageableResponse<ProductDto> pageableResponse = Helper.getPageableResponse(page, ProductDto.class);

		return pageableResponse;
	}

	@Override
	public PageableResponse<ProductDto> searchByTitle(String subTitle, int pageNumber, int pageSize, String sortBy,
			String sortDir) {

		Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
		Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
		Page<Product> page = productRepository.findByTitleContaining(subTitle, pageable);

		PageableResponse<ProductDto> pageableResponse = Helper.getPageableResponse(page, ProductDto.class);
		return pageableResponse;
	}

	@Override
	public PageableResponse<ProductDto> getProductByCategory(String categoryId, int pageNumber, int pageSize,
			String sortBy, String sortDir) {
		Category category = categpryRepo.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category not found with Id: " +categoryId));
		
		Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
		Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
		
		Page<Product> page =productRepository.findByCategory(category, pageable);
		PageableResponse<ProductDto> pageableResponse = Helper.getPageableResponse(page, ProductDto.class);
		
		return pageableResponse;
	}

	

}
