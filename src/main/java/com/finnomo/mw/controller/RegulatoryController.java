package com.finnomo.mw.controller;

import static com.finnomo.mw.constants.APIConstants.API_VERSIONING;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.RegulatoryRequestService;
import com.finnomo.mw.util.SearchCriteria;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@RestController
@RequestMapping(value = API_VERSIONING)
@Slf4j
public class RegulatoryController {


	@Autowired
	private RegulatoryRequestService regulatoryRequestService;

	@PostMapping(APIConstants.REGULATORY_REQUEST)
	public ResponseEntity<Object> getRegulatoryRequestDetails(@RequestBody List<SearchCriteria> criteria, @PageableDefault(size = 1) Pageable pageable,
			HttpServletRequest request) {
		log.info("get regulatory request details");
		ResponseDTO response = regulatoryRequestService.getDetails(criteria, request, pageable);

		return new ResponseEntity<>(response, HttpStatus.OK);

}
}
