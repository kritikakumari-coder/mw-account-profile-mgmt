package com.finnomo.mw.controller;

import static org.springframework.http.HttpStatus.OK;

import java.time.LocalDateTime;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.EmailDto;
import com.finnomo.mw.dto.EnableDisableBioDTO;
import com.finnomo.mw.dto.MerchantUpgradeDto;
import com.finnomo.mw.dto.OrgImageUploadDTO;
import com.finnomo.mw.dto.OrgUpdateBankDto;
import com.finnomo.mw.dto.OrgUpdateDetailDto;
import com.finnomo.mw.dto.OrgUpdateFunctionalityDto;
import com.finnomo.mw.dto.ProfileUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.service.MerchantUpgradeService;
import com.finnomo.mw.service.OrgUpdateService;
import com.finnomo.mw.service.ProfileUpdateService;

import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.UPDATE + APIConstants.ORGANIZATION)
@Slf4j
public class OrganizationUpdateController {

	@Autowired
	private OrgUpdateService orgUpdateService;

	@Autowired
	private ProfileUpdateService profileUpdateService;

	@Autowired
	private MerchantUpgradeService merchantUpgradeService;

	@PostMapping(value = APIConstants.ORG_DETAIL_UPDATE)
	@Operation(summary = "This API is used to update organization details")
	public ResponseEntity<ResponseDTO> orgDetailUpdate(HttpServletRequest request,
			@Valid @RequestBody OrgUpdateDetailDto orgUpdateDetailDto) {
		log.info("orgDetailUpdate() started at: {} with request: {}", LocalDateTime.now(), orgUpdateDetailDto);
		ResponseDTO responseDto = null;
		orgUpdateDetailDto.setRequestType(BORequestType.ORGANIZATION_UPDATE);
		if (orgUpdateDetailDto.getUpdateDetails() != null
				&& orgUpdateDetailDto.getUpdateDetails().getAccountType() != null) {
			log.info("AccountType updation started for AccountType : {}",
					orgUpdateDetailDto.getUpdateDetails().getAccountType());
			responseDto = orgUpdateService.orgUpdateAccountType(request, orgUpdateDetailDto);
		} else {
			log.info("orgDetailUpdate() started at: {} with request: {}", LocalDateTime.now(), responseDto);
			responseDto = orgUpdateService.orgUpdate(request, orgUpdateDetailDto);
		}
		log.info("orgDetailUpdate() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.ORG_BANK_UPDATE)
	@Operation(summary = "This API is used to update organization bank details")
	public ResponseEntity<ResponseDTO> orgBankUpdate(HttpServletRequest request,
			@Valid @RequestBody OrgUpdateBankDto orgUpdateBankDto) {
		log.info("OrgDetailUpdateDTO() started at: {} with request: {}", LocalDateTime.now(), orgUpdateBankDto);
		orgUpdateBankDto.setRequestType(BORequestType.ORGANIZATION_BANK_ACCOUNT_UPDATE);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, orgUpdateBankDto);
		log.info("OrgDetailUpdateDTO() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.ORG_FUNCTIONALITY_UPDATE)
	@Operation(summary = "This API is used to update organization functionality details")
	public ResponseEntity<ResponseDTO> orgFunctionalityUpdate(HttpServletRequest request,
			@Valid @RequestBody OrgUpdateFunctionalityDto orgUpdateFunctionalityDto) {
		log.info("orgFunctionalityUpdate() started at: {} with request: {}", LocalDateTime.now(),
				orgUpdateFunctionalityDto);
		orgUpdateFunctionalityDto.setRequestType(BORequestType.MERCHANT_FUNCTIONALITY_MODIFICATION);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, orgUpdateFunctionalityDto);
		log.info("orgFunctionalityUpdate() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.EMAIL_MOBILE)
	@Operation(summary = "This API is used to update organization email/mobile")
	public ResponseEntity<ResponseDTO> updateOrgEmail(HttpServletRequest request,
			@Valid @RequestBody EmailDto emailDto) {
		log.info("updateOrgEmail() started at: {} with request: {}", LocalDateTime.now(), emailDto);
		String api = request.getRequestURI();
		ResponseDTO responseDto = null;
		if (emailDto.getMobile() != null) {
			log.info("updating mobile: {}", emailDto.getMobile());
			ProfileUpdateDTO mobileDTO = ProfileUpdateDTO.builder().mobile(emailDto.getMobile())
					.customerId(emailDto.getCustomerId()).build();
			responseDto = profileUpdateService.update(request, mobileDTO);
		} else
			responseDto = profileUpdateService.update(api, request, emailDto);
		log.info("updateOrgEmail() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = { APIConstants.ENABLE_DISABLE_BIO_DETAILS })
	@Operation(summary = "This API is used to Update the user Bio details in Mobile Money application. This api invalidates token on success response. So callee must manually logout user to continue")
	@ApiResponses({
			@ApiResponse(code = ResponseCodeConstant.BIOMETRIC_SUCCESS_CODE, message = "SUCCESS", response = ResponseDTO.class),
			@ApiResponse(code = 4001, message = "FAILURE", response = ResponseDTO.class),
			@ApiResponse(code = 5000, message = "EXCEPTION", response = ResponseDTO.class) })
	public ResponseEntity<Object> enableDisableBoiMatrix(HttpServletRequest request,
			@Valid @RequestBody EnableDisableBioDTO dto) {
		String api = APIConstants.ENABLE_DISABLE_BIO_DETAILS;
		log.info(ApplicationConstants.LOG_PREFIX + ", Enable Disable Bio", api, null, null);
		ResponseEntity<Object> responseObject = profileUpdateService.enableDisableBioDetails(request, dto);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseObject);
		return responseObject;
	}

	@PostMapping(value = APIConstants.TYPE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to upgrade a small shop merchant to LFR merchant")
	public ResponseEntity<ResponseDTO> upgradeMerchant(HttpServletRequest request,
			@Valid @RequestBody MerchantUpgradeDto merchantUpgradeDto) {
		log.info("upgrading merchant started, request: {}", merchantUpgradeDto);
		ResponseDTO responseDto = merchantUpgradeService.upgradeMerchant(request, merchantUpgradeDto);
		log.info("upgrading merchant completed, response: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@GetMapping(value = APIConstants.COMPARE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to compare old and new Data of a ticket, ticketCategory: ORGANIZATION_UPDATE, MERCHANT_FUNCTIONALITY_MODIFICATION, ORGANIZATION_BANK_ACCOUNT_UPDATE")
	public ResponseEntity<ResponseDTO> compareTicketData(HttpServletRequest request, @PathVariable Long ticketId) {
		log.info("compareTicketData, request: {}", ticketId);
		ResponseDTO responseDto = orgUpdateService.compareData(request, ticketId);
		log.info("compareTicketData, response: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}
	
	@PostMapping(value = APIConstants.FETCH_NEW_ORG_IMAGES, consumes = "application/json")
	@Operation(summary = "Api is used to retreive multipart images")
	public ResponseEntity<Object> fetchNewOrgImages(HttpServletRequest request,
			@Valid @RequestBody OrgImageUploadDTO orgImageUploadDTO, HttpServletResponse response) {
		String api = APIConstants.UPDATE + APIConstants.ORGANIZATION + APIConstants.FETCH_NEW_ORG_IMAGES;
		log.info(ApplicationConstants.LOG_PREFIX + ", fetch org new images uploaded", api, null, orgImageUploadDTO);
		ResponseDTO responseObject = orgUpdateService.fetchNewOrgImages(request, orgImageUploadDTO,
				api);
		log.info(ApplicationConstants.LOG_PREFIX + ApplicationConstants.COMPLETED_LOG_PREFIX, api, null, null,
				responseObject);
		return new ResponseEntity<>(responseObject, HttpStatus.OK);
	}

}
