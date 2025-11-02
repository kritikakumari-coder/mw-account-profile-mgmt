/**
 * 
 */
package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.finnomo.mw.dto.AdjustmentUserDetailsDTO;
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

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.FETCH + APIConstants.CUSTOMER)
@Slf4j
public class CustomerFetchController {
	@Autowired
	private FetchService fetchService;

	@PostMapping(value = APIConstants.BALANCE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch customer balance")
	public ResponseEntity<ResponseDTO> viewCustomerBalance(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewCustomerBalance started-> request: {}", fetchDto);
		setCustomerUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.BALANCE);

		log.info("viewCustomerBalance completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.AML_RFI, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch customer aml RFI")
	public ResponseEntity<ResponseDTO> viewCustomerAmlRfiData(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("viewCustomerAmlRfiData started-> request: {}", fetchDto);
		setCustomerUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.AML_RFI, pageable);

		log.info("viewCustomerAmlRfiData completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	private void setCustomerUserType(FetchDto fetchDto) {
		fetchDto.setUserType(UserType.CUSTOMER);
	}

	@PostMapping(value = APIConstants.WALLET_DETAILS, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch customer wallet details")
	public ResponseEntity<ResponseDTO> fetchCustomerWallet(HttpServletRequest request,
			@Valid @RequestBody(required = true) FetchDto fetchDto,
			@PageableDefault(page = ApplicationConstants.DEFAULT_PAGE_NUMBER, size = ApplicationConstants.DEFAULT_PAGE_SIZE, sort = {
					ApplicationConstants.CUSTOMER_ID }) Pageable pageable) {
		log.info("fetchCustomerWallet started-> request: {}", fetchDto);
		setCustomerUserType(fetchDto);
		ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.WALLET);
		log.info("fetchCustomerWallet completed-> request: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

    @PostMapping(value = APIConstants.ADJUSTMENT_USER_DETAILS, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "This API is used to fetch adjustment user details")
    public ResponseEntity<ResponseDTO> adjustmentUserDetails(HttpServletRequest request,
                                                           @Valid @RequestBody(required = true) AdjustmentUserDetailsDTO adjustmentUserDetailsDTO) {
        log.info("fetchCustomerWallet started-> request: {}", adjustmentUserDetailsDTO);
        ResponseDTO responseDto = fetchService.fetchAdjustmentUserDetails(adjustmentUserDetailsDTO);
        log.info("fetchCustomerWallet completed-> request: {}", responseDto);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

}
