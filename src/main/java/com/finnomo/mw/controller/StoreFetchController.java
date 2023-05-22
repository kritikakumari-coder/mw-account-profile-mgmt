package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.StoreFetchServiceImpl;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.STORE)
@Slf4j
public class StoreFetchController {
	
	@Autowired
	private StoreFetchServiceImpl storeFetchService;
	
	@GetMapping(value = APIConstants.SLASH + APIConstants.PATH_VARIABLE_ID, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> fetchAgentData(HttpServletRequest request,
			@PathVariable Long id) {
		log.info("Fetching store data with id : {}", id);
		ResponseDTO responseDto = storeFetchService.fetchStoreById(id);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

}
