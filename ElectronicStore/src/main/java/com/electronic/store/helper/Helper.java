package com.electronic.store.helper;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;

import com.electronic.store.dtos.PageableResponse;
import com.electronic.store.dtos.UserDto;
import com.electronic.store.entities.User;

public class Helper {
	
	public static <U,V> PageableResponse<V> getPageableResponse(Page<U> page, Class<V> type) {
		
	//U - entity, V-dto
		
		List<U> entity = page.getContent();
		List<V> dtoList = entity.stream().map(object -> new ModelMapper().map(object, type)).collect(Collectors.toList());
		
		PageableResponse<V> response=new PageableResponse();
		response.setContent(dtoList);
		response.setPageNumber(page.getNumber());
		response.setPagesize(page.getSize());
		response.setTotalElements(page.getTotalElements());
		response.setTotalPages(page.getTotalPages());
		response.setLastPage(page.isLast());
		
		return response;
		
	}

}

/* This class is used to convert the entity(User) object to Dto of Object of PageableResponse , common to all other modules
 * 
 * 
 * */
