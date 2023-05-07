package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.MerchantUpgradeDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.MerchantUpgradeService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.ORGANIZATION)
@Slf4j
public class OrganizationController {

	@Autowired
	private MerchantUpgradeService merchantUpgradeService;

	@PostMapping(value = APIConstants.UPGRADE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> upgradeMerchant(HttpServletRequest request,
			@Valid @RequestBody MerchantUpgradeDto merchantUpgradeDto) {
		log.info("upgrading merchant started, request: {}", merchantUpgradeDto);
		ResponseDTO responseDto = merchantUpgradeService.upgradeMerchant(request, merchantUpgradeDto);
		log.info("upgrading merchant completed, response: {}", responseDto);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

}
