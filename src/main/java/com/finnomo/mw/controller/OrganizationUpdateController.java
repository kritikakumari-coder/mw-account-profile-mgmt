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
import com.finnomo.mw.dto.EmailDto;
import com.finnomo.mw.dto.OrgBankUpdateDTO;
import com.finnomo.mw.dto.OrgDetailUpdateDTO;
import com.finnomo.mw.dto.OrgFunctionalityUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.ResubmitOrgKycDTO;
import com.finnomo.mw.dto.UpdateOrgKycExpiryDTO;
import com.finnomo.mw.enums.BORequestType;
import com.finnomo.mw.service.OrgUpdateService;
import com.finnomo.mw.service.ProfileUpdateService;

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
			@Valid @RequestBody OrgDetailUpdateDTO orgDetailUpdateDTO) {
		log.info("orgDetailUpdate() started at: {} with request: {}", LocalDateTime.now(), orgDetailUpdateDTO);
		orgDetailUpdateDTO.setRequestType(BORequestType.UPDATE_ORG_DETAIL);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, orgDetailUpdateDTO);
		log.info("orgDetailUpdate() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.ORG_BANK_UPDATE)
	public ResponseEntity<Object> orgBankUpdate(HttpServletRequest request,
			@Valid @RequestBody OrgBankUpdateDTO orgBankUpdateDTO) {
		log.info("OrgDetailUpdateDTO() started at: {} with request: {}", LocalDateTime.now(), orgBankUpdateDTO);
		orgBankUpdateDTO.setRequestType(BORequestType.UPDATE_ORG_BANK_ACCOUNT);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, orgBankUpdateDTO);
		log.info("OrgDetailUpdateDTO() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.ORG_FUNCTIONALITY_UPDATE)
	public ResponseEntity<Object> orgFunctionalityUpdate(HttpServletRequest request,
			@Valid @RequestBody OrgFunctionalityUpdateDTO orgFunctionalityUpdateDTO) {
		log.info("orgFunctionalityUpdate() started at: {} with request: {}", LocalDateTime.now(),
				orgFunctionalityUpdateDTO);
		orgFunctionalityUpdateDTO.setRequestType(BORequestType.MERCHANT_FUNCTIONALITY);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, orgFunctionalityUpdateDTO);
		log.info("orgFunctionalityUpdate() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.ORG_KYC_EXPIRY)
	public ResponseEntity<Object> orgKycExpiryUpdate(HttpServletRequest request,
			@Valid @RequestBody UpdateOrgKycExpiryDTO updateOrgKycExpiryDTO) {
		log.info("orgKycExpiryUpdate() started at: {} with request: {}", LocalDateTime.now(), updateOrgKycExpiryDTO);
		updateOrgKycExpiryDTO.setRequestType(BORequestType.UPDATE_ORG_KYC);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, updateOrgKycExpiryDTO);
		log.info("orgKycExpiryUpdate() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
		return new ResponseEntity<>(responseDto, OK);
	}

	@PostMapping(value = APIConstants.ORG_KYC_RESUBMIT)
	public ResponseEntity<Object> orgKycResubmitUpdate(HttpServletRequest request,
			@Valid @RequestBody ResubmitOrgKycDTO resubmitOrgKycDTO) {
		log.info("orgKycResubmitUpdate() started at: {} with request: {}", LocalDateTime.now(), resubmitOrgKycDTO);
		resubmitOrgKycDTO.setRequestType(BORequestType.RESUBMIT_ORG_KYC);
		ResponseDTO responseDto = orgUpdateService.orgUpdate(request, resubmitOrgKycDTO);
		log.info("orgKycResubmitUpdate() completed at: {} with response: {}", LocalDateTime.now(), responseDto);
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

}
