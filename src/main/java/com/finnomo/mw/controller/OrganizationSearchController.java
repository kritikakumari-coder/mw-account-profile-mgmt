package com.finnomo.mw.controller;

import static com.finnomo.mw.constants.APIConstants.API_VERSIONING;
import static com.finnomo.mw.constants.APIConstants.SEARCH;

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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = API_VERSIONING + SEARCH + APIConstants.ORGANIZATION)
@Slf4j
public class OrganizationSearchController {

	@Autowired
	private SearchService searchService;

	private void setOrganizationUserType(SearchDto searchDto) {
		searchDto.setUserType(UserType.ORGANIZATION);
	}

	@PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to search Organization on the basis of many filters", description = "This is a general search API, which in returns all searched fields")
	public ResponseEntity<ResponseDTO> searchOrganization(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganization started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.search(request, searchDto, pageable);

		log.info("searchOrganization completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.KYC_LIST, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to search Organization on the basis of many filters and return Kyc List")
	public ResponseEntity<ResponseDTO> searchOrganizationKycList(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationKycList started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, SearchUserEnum.KYC, pageable);
		log.info("searchOrganizationKycList completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.WALLET, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to search Organization on the basis of many filters and return wallet")
	public ResponseEntity<ResponseDTO> searchOrganizationWallet(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationWallet started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchWalletDetails(request, searchDto, pageable);

		log.info("searchOrganizationWallet completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = "/{key}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to search Organization on the basis of many filters and return specific information requested")
	public ResponseEntity<ResponseDTO> searchOrganizationProfile(HttpServletRequest request,
			@Schema(description = "search specific detail", allowableValues = { "profile", "org-detail", "kyc",
					"address", "rfi", "lock", "sub-kyc", "signatory", "bank", "agent", "agent-code",
					"additional-fields", "functionality" }) @PathVariable String key,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationSpecific Detail started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable, getSearchEnum(key));

		log.info("searchOrganizationSpecific Detail  completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	private SearchUserEnum getSearchEnum(String key) {
		switch (key) {
		case "profile":
			return SearchUserEnum.PROFILE;
		case "org-detail":
			return SearchUserEnum.ORGANIZATION_DETAIL;
		case "kyc":
			return SearchUserEnum.KYC;
		case "address":
			return SearchUserEnum.ADDRESS;
		case "rfi":
			return SearchUserEnum.RFI;
		case "lock":
			return SearchUserEnum.LOCK;
		case "sub-kyc":
			return SearchUserEnum.SUB_KYC;
		case "signatory":
			return SearchUserEnum.SIGNATORY;
		case "additional-fields":
			return SearchUserEnum.ORG_ADDITIONAL_FIELDS;
		case "bank":
			return SearchUserEnum.ORG_BANK;
		case "agent-code":
			return SearchUserEnum.AGENT_CODE;
		case "agent":
			return SearchUserEnum.AGENT_DETAIL;
		case "functionality":
			return SearchUserEnum.FUNCTIONALITY;
		case "commission":
			return SearchUserEnum.ORG_COMMISSION;
		default:
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
	}

}
