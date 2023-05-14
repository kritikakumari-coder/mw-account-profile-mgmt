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

@RestController
@RequestMapping(value = API_VERSIONING + SEARCH + APIConstants.ORGANIZATION)
@Slf4j
public class OrganizationSearchController {

	@Autowired
	private SearchService searchService;

	@PostMapping(value = APIConstants.PROFILE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationProfile(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationDetail started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.PROFILE);

		log.info("searchOrganizationDetail completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.ORG_DETAIL, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationDetail(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationDetail started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.ORGANIZATION_DETAIL);

		log.info("searchOrganizationDetail completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.KYC, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationKyc(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationKyc started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable, SearchUserEnum.KYC);

		log.info("searchOrganizationKyc completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.ADDRESS, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationAddress(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationAddress started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.ADDRESS);

		log.info("searchOrganizationAddress completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.RFI, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationRFI(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationRFI started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable, SearchUserEnum.RFI);

		log.info("searchOrganizationRFI completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.LOCK, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationLock(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationLock started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable, SearchUserEnum.LOCK);

		log.info("searchOrganizationLock completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.SUB_KYC, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationSubKyc(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationSubKyc started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.SUB_KYC);

		log.info("searchOrganizationSubKyc completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.SIGNATORY, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationSignatory(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationSignatory started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.SIGNATORY);

		log.info("searchOrganizationSignatory completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganization(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganization started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.search(request, searchDto, pageable);

		log.info("searchOrganization completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.WALLET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationWallet(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationWallet started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.WALLET);

		log.info("searchOrganizationWallet completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	private void setOrganizationUserType(SearchDto searchDto) {
		searchDto.setUserType(UserType.ORGANIZATION);
	}

	@PostMapping(value = APIConstants.KYC_LIST, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationKycList(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationKycList started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, SearchUserEnum.KYC, pageable);
		log.info("searchOrganizationKycList completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.ADDITIONAL_FIELDS, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationAdditionalFields(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationAdditionalFields started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.ORG_ADDITIONAL_FIELDS);
		log.info("searchOrganizationAdditionalFields completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.BANK, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationBank(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationBankList started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.ORG_BANK);
		log.info("searchOrganizationBankList completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.AGENT_CODE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationAgentCode(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationAgentCode started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.AGENT_CODE);
		log.info("searchOrganizationAgentCode completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.AGENT, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationAgentDetail(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationAgentDetail started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.AGENT_DETAIL);
		log.info("searchOrganizationAgentDetail completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.FUNCTIONALITY, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> searchOrganizationFunctionality(HttpServletRequest request,
			@Valid @RequestBody(required = true) SearchDto searchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("searchOrganizationFunctionality started-> request: {}", searchDto);
		setOrganizationUserType(searchDto);
		ResponseDTO responseDto = searchService.searchSpecificDetail(request, searchDto, pageable,
				SearchUserEnum.FUNCTIONALITY);
		log.info("searchOrganizationFunctionality completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

}
