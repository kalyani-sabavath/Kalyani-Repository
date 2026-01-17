package com.electronic.store.dtos;

import java.util.List;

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
public class PageableResponse<V> {
	
	private List<V> content;
	private int pageNumber;
	private int pagesize;
	private long totalElements;
	private int totalPages;
	private boolean lastPage;

}

/* This class is used to customize the pagiable response
 * 
 * 
 * */
