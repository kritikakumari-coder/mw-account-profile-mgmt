package com.finnomo.mw.controller;

import static org.springframework.http.HttpStatus.OK;

import java.time.LocalDateTime;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.EmailDto;
import com.finnomo.mw.dto.EnableDisableBioDTO;
import com.finnomo.mw.dto.OrgUpdateBankDto;
import com.finnomo.mw.dto.OrgUpdateDetailDto;
import com.finnomo.mw.dto.OrgUpdateFunctionalityDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.service.OrgUpdateService;
import com.finnomo.mw.service.ProfileUpdateService;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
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

	@PostMapping(value = APIConstants.ORG_DETAIL_UPDATE)
	public ResponseEntity<Object> orgDetailUpdate(HttpServletRequest request,
			@Valid @RequestBody OrgUpdateDetailDto orgUpdateDetailDto) {
		log.info("orgDetailUpdate() started at: {} with request: {}", LocalDateTime.now(), orgUpdateDetailDto);
		orgUpdateDetailDto.setRequestType(BORequestType.UPDATE_ORG_DETAIL);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, orgUpdateDetailDto);
		log.info("orgDetailUpdate() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.ORG_BANK_UPDATE)
	public ResponseEntity<Object> orgBankUpdate(HttpServletRequest request,
			@Valid @RequestBody OrgUpdateBankDto orgUpdateBankDto) {
		log.info("OrgDetailUpdateDTO() started at: {} with request: {}", LocalDateTime.now(), orgUpdateBankDto);
		orgUpdateBankDto.setRequestType(BORequestType.UPDATE_ORG_BANK_ACCOUNT);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, orgUpdateBankDto);
		log.info("OrgDetailUpdateDTO() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.ORG_FUNCTIONALITY_UPDATE)
	public ResponseEntity<Object> orgFunctionalityUpdate(HttpServletRequest request,
			@Valid @RequestBody OrgUpdateFunctionalityDto orgUpdateFunctionalityDto) {
		log.info("orgFunctionalityUpdate() started at: {} with request: {}", LocalDateTime.now(),
				orgUpdateFunctionalityDto);
		orgUpdateFunctionalityDto.setRequestType(BORequestType.MERCHANT_FUNCTIONALITY);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, orgUpdateFunctionalityDto);
		log.info("orgFunctionalityUpdate() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}
	
	@PostMapping(value = APIConstants.EMAIL)
	public ResponseEntity<Object> updateOrgEmail(HttpServletRequest request,
			@Valid @RequestBody EmailDto emailDto) {
		log.info("updateOrgEmail() started at: {} with request: {}", LocalDateTime.now(), emailDto);
		String api = request.getRequestURI();
		ResponseDTO responseDto = profileUpdateService.update(api, request, emailDto);
		log.info("updateOrgEmail() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}
	
	@PostMapping(value = { APIConstants.ENABLE_DISABLE_BIO_DETAILS })
	@ApiOperation(value = "This API is used to Update the user Bio details in Mobile Money application. This api invalidates token on success response. So callee must manually logout user to continue")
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

}
