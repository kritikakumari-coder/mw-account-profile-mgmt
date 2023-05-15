package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchDto;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.service.SearchService;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.SEARCH + APIConstants.CUSTOMER)
@Slf4j
public class CustomerSearchController {

	@Autowired
	private SearchService searchService;

	@PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomer(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomer started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.search(request, searchDto, pageable);

		log.info("searchCustomer completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.KYC_LIST, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerKycList(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerKycList started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, SearchUserEnum.KYC, pageable);
		log.info("searchCustomerKycList completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.WALLET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerWallet(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerWallet started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchWalletDetails(request, searchDto, pageable);

		log.info("searchCustomerWallet completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = "/{key}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerSpecificDetail(HttpServletRequest request, @PathVariable String key,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerSpecific Detail started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable, getSearchEnum(key));

		log.info("searchCustomerSpecific Detail completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	private SearchUserEnum getSearchEnum(String key) {
		switch (key) {
		case "profile":
			return SearchUserEnum.PROFILE;
		case "kyc":
			return SearchUserEnum.KYC;
		case "address":
			return SearchUserEnum.ADDRESS;
		case "rfi":
			return SearchUserEnum.RFI;
		case "lock":
			return SearchUserEnum.LOCK;
		case "additional-fields":
			return SearchUserEnum.CUSTOMER_ADDITIONAL_FIELDS;
		default:
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
	}

	private void setCustomerUserType(SearchDto searchDto) {
		searchDto.setUserType(UserType.CUSTOMER);
	}

}
