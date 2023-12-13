/**
 * 
 */
package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.GetCustomerHistoryDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.CustomerHistoryService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Slf4j
@RestController
@RequestMapping(APIConstants.API_VERSIONING)
public class CustomerHistoryController {

	@Autowired
	private CustomerHistoryService customerHistoryService;

	@PostMapping(APIConstants.GET_CUST_BY_AGENT)
	@Operation(summary = "This API is to GET_CUST_BY_AGENT ")
	public ResponseEntity<Object> getCustomerByAgent(HttpServletRequest request,
			@RequestBody GetCustomerHistoryDTO historyDto, @PageableDefault(page = 0, size = 1, sort = {
					"createdTimestamp" }, direction = Sort.Direction.DESC) Pageable pageable) {
		String api = APIConstants.GET_CUST_BY_AGENT;
		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		ResponseDTO response = customerHistoryService.getCustomerByAgent(request, historyDto, pageable, api);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				response);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}
}
