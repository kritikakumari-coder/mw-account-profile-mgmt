package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.service.FetchService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.FETCH + APIConstants.ORGANIZATION)
@Slf4j
public class OrganizationFetchController {

	@Autowired
	private FetchService fetchService;

	@PostMapping(value = APIConstants.UPDATED_ORG_DETAILS, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> viewUpdatedOrgDetails(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewUpdatedOrgDetails started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto,
				SearchUserEnum.UPDATED_ORG_DTLS);

		log.info("viewUpdatedOrgDetails completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}
	private void setOrganizationUserType(FetchDto fetchDto) {
		fetchDto.setUserType(UserType.ORGANIZATION);
	}

}
