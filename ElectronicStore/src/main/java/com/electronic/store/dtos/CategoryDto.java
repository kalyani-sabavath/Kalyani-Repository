package com.electronic.store.dtos;


import java.util.ArrayList;
import java.util.List;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class CategoryDto {
	


	private String categoryId;

	@NotBlank(message="title required ! !")
	@Size(min=4, message="title must be of minimum 4 characters ! !")
	private String title;
	
    @NotBlank(message="Description required ! !")
	private String description;
	
	private String  coverImage;
//	private List<ProductDto> products=new ArrayList<ProductDto>();

}
