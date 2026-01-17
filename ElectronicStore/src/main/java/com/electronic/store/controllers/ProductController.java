package com.electronic.store.controllers;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.electronic.store.dtos.ApiResponseMessage;
import com.electronic.store.dtos.ImageResponse;
import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.dtos.ProductDto;
import com.electronic.store.services.FileService;
import com.electronic.store.services.ProductService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/products")
@Tag(name = "Product Controller", description = "Rest Api's related to perform product operations ! !")
public class ProductController {
	
	@Autowired
	private ProductService productService;
	
	@Value("${product.profile.image.path}")
	private String imagePath;
	
	@Autowired
	private FileService fileService;
	
	//create 
	@PostMapping
	public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductDto productDto){
		
		ProductDto productDto1 = productService.createProduct(productDto);
		
		return new ResponseEntity(productDto1,HttpStatus.CREATED);
	}
	
	//update
	
	@PutMapping("/{productId}")
	public ResponseEntity<ProductDto> updateProduct(
			@Valid @RequestBody ProductDto productDto,
			@PathVariable("productId") String productid	
			){
		
		ProductDto updateproductDto = productService.updateProduct(productDto, productid);
		
		return new ResponseEntity(updateproductDto,HttpStatus.OK);
	}
	
	//delete
	
	@DeleteMapping("/{productId}")
	public ResponseEntity<ApiResponseMessage> deleteProduct(@PathVariable("productId") String productid){
		
		
		productService.deleteProduct(productid);
		
		ApiResponseMessage response = ApiResponseMessage.builder().message("product deleted successfully ! !").status(HttpStatus.OK).success(true).build();
		return new ResponseEntity(response,HttpStatus.OK);
	}
	
	
	//get single product
	
	@GetMapping("/{productId}")
	public ResponseEntity<ProductDto> getSingleProduct(@PathVariable("productId") String productid){
		
		ProductDto singleProduct = productService.getSingleProduct(productid);
		
		return new ResponseEntity(singleProduct,HttpStatus.OK);
	}
	
	//get All products
	
		@GetMapping
		public ResponseEntity<PageableResponse<ProductDto>> getAllProducts(
				
				@RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
				@RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
				@RequestParam(value="sortBy",defaultValue = "title",required = false) String sortBy,
				@RequestParam(value="sortDir",defaultValue = "asc",required = false) String sortDir
				
				){
			
			PageableResponse allProducts = productService.getAllProducts(pageNumber, pageSize, sortBy, sortDir);
			
			return new ResponseEntity(allProducts,HttpStatus.OK);
			
		}
	
	//get product live
		
		@GetMapping("/live")
		public ResponseEntity<PageableResponse<ProductDto>> getAllProductsLive(
				
				@RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
				@RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
				@RequestParam(value="sortBy",defaultValue = "title",required = false) String sortBy,
				@RequestParam(value="sortDir",defaultValue = "asc",required = false) String sortDir
				
				){
			
			PageableResponse allProducts = productService.getAllProductsLive(pageNumber, pageSize, sortBy, sortDir);
			
			return new ResponseEntity(allProducts,HttpStatus.OK);
			
		}
		
		//search product by title 
		
		@GetMapping("/search/{query}")
		public ResponseEntity<PageableResponse<ProductDto>> searchProduct(
				@PathVariable("query") String subTitle,
				@RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
				@RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
				@RequestParam(value="sortBy",defaultValue = "title",required = false) String sortBy,
				@RequestParam(value="sortDir",defaultValue = "asc",required = false) String sortDir
					
				){
			
			PageableResponse allProducts = productService.searchByTitle(subTitle, pageNumber, pageSize, sortBy, sortDir);
			
			return new ResponseEntity(allProducts,HttpStatus.OK);
			
		}
		
		//upload Image
		@PostMapping("/image/{productId}")
		public ResponseEntity<ImageResponse> uplaodProductImage(
				
				@PathVariable String productId,
				@RequestParam("productImage") MultipartFile imageFile
				) throws IOException{
			
			String fileName = fileService.uploadFile(imageFile, imagePath);
			
			ProductDto productDto = productService.getSingleProduct(productId);
			
			productDto.setProductImage(fileName);
			ProductDto updateProduct = productService.updateProduct(productDto, productId);
			
			ImageResponse imageResponse = ImageResponse.builder().imageName(updateProduct.getProductImage()).message("Product Image Successfully uploaded !!").status(HttpStatus.OK).success(true).build();
			
			return new ResponseEntity(imageResponse,HttpStatus.OK);
			
		}
		
		//serve Image
		
		@GetMapping("/image/{productId}")
		public void serveImgae(@PathVariable String productId,HttpServletResponse response) throws IOException {
			
			ProductDto productDto = productService.getSingleProduct(productId);
			String productImage = productDto.getProductImage();
			
			InputStream resource = fileService.getResource(imagePath, productImage);
			
			response.setContentType(MediaType.IMAGE_JPEG_VALUE);
			StreamUtils.copy(resource, response.getOutputStream());
			
		}
		

}
