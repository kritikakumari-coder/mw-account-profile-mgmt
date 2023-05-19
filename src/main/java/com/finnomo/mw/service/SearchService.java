package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.data.domain.Pageable;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchDto;
import com.finnomo.mw.enums.SearchUserEnum;

public interface SearchService {

	ResponseDTO searchSpecificDetail(HttpServletRequest request, SearchDto searchDto, Pageable pageable,
			SearchUserEnum searchUserEnum);

	ResponseDTO search(HttpServletRequest request, SearchDto searchDto, Pageable pageable);

	default ResponseDTO searchSpecificDetail(HttpServletRequest request, @Valid SearchDto searchDto,
			SearchUserEnum searchUserEnum, Pageable pageable) {
		// do own implementation
		return null;
	}

	ResponseDTO searchWalletDetails(HttpServletRequest request, SearchDto searchDto, Pageable pageable);

}
