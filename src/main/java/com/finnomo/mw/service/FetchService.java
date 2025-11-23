package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.finnomo.mw.dto.AdjustmentUserDetailsDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchOrgSubTypeDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.SearchUserEnum;

public interface FetchService {

	ResponseDTO fetchSpecificDetail(HttpServletRequest request, FetchDto fetchDto,
			SearchUserEnum searchUserEnum);

	ResponseDTO fetch(HttpServletRequest request, FetchDto fetchDto);

	ResponseDTO fetchSpecificDetail(HttpServletRequest request, @Valid FetchDto fetchDto, SearchUserEnum wallet,
			Pageable pageable);

	ResponseEntity<Object> fetchOrgSubType(HttpServletRequest request, @Valid FetchOrgSubTypeDTO fetchOrgSubTypeDTO);

    ResponseDTO fetchAdjustmentUserDetails(@Valid AdjustmentUserDetailsDTO adjustmentUserDetailsDTO);

}
