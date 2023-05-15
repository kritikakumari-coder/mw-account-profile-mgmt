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
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchDto;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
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

	@PostMapping(value = APIConstants.PROFILE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerProfile(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerProfile started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.PROFILE);

		log.info("searchCustomerProfile completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.KYC, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerKyc(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerKyc started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable, SearchUserEnum.KYC);

		log.info("searchCustomerKyc completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.ADDRESS, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerAddress(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerAddress started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.ADDRESS);

		log.info("searchCustomerAddress completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.RFI, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerRFI(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerRFI started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable, SearchUserEnum.RFI);

		log.info("searchCustomerRFI completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.LOCK, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerLock(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerLock started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable, SearchUserEnum.LOCK);

		log.info("searchCustomerLock completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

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

	@PostMapping(value = APIConstants.WALLET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerWallet(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerWallet started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.WALLET);

		log.info("searchCustomerWallet completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.ADDITIONAL_FIELDS, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerAdditionalFields(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerAdditionalFields started-> request: {}", searchDto);
		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.CUSTOMER_ADDITIONAL_FIELDS);

		log.info("searchCustomerAdditionalFields completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	private void setCustomerUserType(SearchDto searchDto) {
		searchDto.setUserType(UserType.CUSTOMER);
	}

	@PostMapping(value = APIConstants.KYC_LIST, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchCustomerKycList(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchCustomerKycList started-> request: {}", searchDto);
//		setCustomerUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, SearchUserEnum.KYC, pageable);
		log.info("searchCustomerKycList completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

}
