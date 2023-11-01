package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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
import com.finnomo.mw.dto.FetchOrgSubTypeDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.service.FetchService;

import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.FETCH + APIConstants.ORGANIZATION)
@Slf4j
public class OrganizationFetchController {

	@Autowired
	private FetchService fetchService;

	@PostMapping(value = APIConstants.UPDATED_ORG_DETAILS, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch updated org details")
	public ResponseEntity<ResponseDTO> viewUpdatedOrgDetails(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewUpdatedOrgDetails started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.UPDATED_ORG_DTLS,
				pageable);

		log.info("viewUpdatedOrgDetails completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.UPDATED_ORG_BANK_DETAILS, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch updated org bank details")
	public ResponseEntity<ResponseDTO> viewUpdatedOrgBankDetails(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewUpdatedOrgBankDetails started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto,
				SearchUserEnum.UPDATED_ORG_BANK_DTLS, pageable);

		log.info("viewUpdatedOrgBankDetails completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.BALANCE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch balance")
	public ResponseEntity<ResponseDTO> viewOrgBalance(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewOrgBalance started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.BALANCE, pageable);

		log.info("viewOrgBalance completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.AML_RFI, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch AML RFI details")
	public ResponseEntity<ResponseDTO> viewOrgAmlRfiData(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewOrgAmlRfiData started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.AML_RFI, pageable);

		log.info("viewOrgAmlRfiData completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.ACCESS_ROLES, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch access roles")
	public ResponseEntity<ResponseDTO> viewOrgAccessRoles(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewOrgAccessRoles started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.ACCESS_ROLES,
				pageable);

		log.info("viewOrgAccessRole completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.ORG_ACCESS_FUNC, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch org access functionality")
	public ResponseEntity<ResponseDTO> viewOrgAccessFunctionalities(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewOrgAccessFunctionalities started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.ORG_ACCESS_FUNC,
				pageable);

		log.info("viewOrgAccessFunctionalities completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	private void setOrganizationUserType(FetchDto fetchDto) {
		fetchDto.setUserType(fetchDto.getUserType()==null?UserType.ORGANIZATION:fetchDto.getUserType());
	}

	@PostMapping(value = APIConstants.AGENTS, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch org agents")
	public ResponseEntity<ResponseDTO> viewOrgAgentDetail(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewOrgAgentDetail started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.ORG_AGENT,
				pageable);

		log.info("viewOrgAgentDetail completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.SIGNATORY, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch org signatory")
	public ResponseEntity<ResponseDTO> fetchOrganizationSignatory(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("fetchOrganizationSignatory started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.SIGNATORY,
				pageable);

		log.info("fetchOrganizationSignatory completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.WALLET_DETAILS, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch wallet details")
	public ResponseEntity<ResponseDTO> fetchOrganizationWallet(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("fetchOrganizationWallet started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.WALLET);
		log.info("fetchOrganizationWallet completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.STORES, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch stores")
	public ResponseEntity<ResponseDTO> viewOrgStoreList(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewOrgStoreList started-> request: {}", fetchDto);
		if (fetchDto.getUserType() == null) {
			setOrganizationUserType(fetchDto);
		}
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.ORG_STORE,
				pageable);

		log.info("viewOrgStoreList completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}
	@PostMapping(value = APIConstants.AGENTS+APIConstants.ACCESS_RIGHTS, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch org agent access rights")
	public ResponseEntity<ResponseDTO> viewOrgAgentAceesRightsDetail(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewOrgAgentAceesRightsDetail started-> request: {}", fetchDto);
		setOrganizationUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.AGENT_ACCESS_RIGHTS,
				pageable);

		log.info("viewOrgAgentAceesRightsDetail completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}
	
	@PostMapping(value = APIConstants.TERMINAL, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch terminal")
	public ResponseEntity<ResponseDTO> viewOrgTerminalList(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE) Pageable pageable) {
		log.info("viewOrgTerminalList started-> request: {}", fetchDto);
		if (fetchDto.getUserType() == null) {
			setOrganizationUserType(fetchDto);
		}
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.TERMINAL,
				pageable);

		log.info("viewOrgTerminalList completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	
	@PostMapping(value = { APIConstants.FETCH_ORG_SUB_TYPES})
	@ApiOperation(value = "This API is used in M2M transfer to return small shop merchant and merchant userSubTypes only, for a user mobile", consumes = "application/json")
	public ResponseEntity<Object> fetchOrgSubTypes(HttpServletRequest request,
			HttpServletResponse response, @Valid @RequestBody FetchOrgSubTypeDTO fetchOrgSubTypeDTO ) {
		String api = APIConstants.FETCH_ORG_SUB_TYPES;
		log.info(ApplicationConstants.LOG_PREFIX + ", Inside API", api, null, null);
		return fetchService.fetchOrgSubType(request,fetchOrgSubTypeDTO);
	}
}
