package com.finnomo.mw.dto;

import org.springframework.data.domain.Pageable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaginationDataObject {
	
	private Long totalElements;
	
	private Integer totalPages;
	
	private Pageable pageData;

}
