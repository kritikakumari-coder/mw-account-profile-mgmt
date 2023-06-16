package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UpdateKycDto;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.JourneyCustomerIdMapping;
import com.finnomo.mw.repo.JourneyCustomerIdMappingRepository;
import com.finnomo.mw.service.KycService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.UPDATE + APIConstants.KYC)
@Slf4j
public class UpdateKycController {

	@Autowired
	private KycService kycService;

	@PostMapping(value = APIConstants.CUSTOMER)
	@Operation(summary = "This API is used to update customer KYC")
	public ResponseEntity<ResponseDTO> updateCustomerKyc(HttpServletRequest request,
			@RequestBody UpdateKycDto updateKycDto) {
		log.info("updateCustomerKyc() started with request: {}", updateKycDto);
		updateKycDto.setUserType(UserType.CUSTOMER);
		ResponseDTO responseDTO = kycService.updateKyc(request, updateKycDto);
		log.info("updateCustomerKyc() completed with request: {}", responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@Autowired
	JourneyCustomerIdMappingRepository repo;
	
	@PostMapping("/test")
	public JourneyCustomerIdMapping test(HttpServletRequest request, @RequestBody JourneyCustomerIdMapping data) {
		log.info("fetching otp data from started");
		return repo.findByJourneyCode(data.getJourneyCode());

	}
}
