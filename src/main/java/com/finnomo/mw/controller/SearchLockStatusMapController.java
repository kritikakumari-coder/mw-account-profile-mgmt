package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchLockStatusDTO;
import com.finnomo.mw.service.SearchLockStatusService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.SEARCH)
@Slf4j
public class SearchLockStatusMapController {
	
	@Autowired
	private SearchLockStatusService searchLockStatusService;

	@PostMapping(value = APIConstants.LOCK_STATUS)
	public ResponseEntity<Object> fetchLockStatus(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchLockStatusDTO searchLockStatusDto
			) {
		
		log.info("searchLockStatus started-> request: {}", searchLockStatusDto);
		ResponseDTO responseDto = searchLockStatusService.searchUserLockStatus(request, searchLockStatusDto);

		log.info("searchLockStatus completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}
}
