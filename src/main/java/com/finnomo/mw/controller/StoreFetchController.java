package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.StoreFetchDTO;
import com.finnomo.mw.service.StoreFetchServiceImpl;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.FETCH)
@Slf4j
public class StoreFetchController {
	
	@Autowired
	private StoreFetchServiceImpl storeFetchService;
	
	@PostMapping(value = APIConstants.STORE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> fetchAgentData(HttpServletRequest request,
			@Valid @RequestBody(required = true) StoreFetchDTO fetchDto) {
		log.info("Fetching store data with id : {}", fetchDto.getStoreId());
		ResponseDTO responseDto = storeFetchService.fetchStoreById(fetchDto.getStoreId());
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

}
