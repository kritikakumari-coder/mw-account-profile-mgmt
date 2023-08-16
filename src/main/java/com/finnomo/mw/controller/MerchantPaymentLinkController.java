package com.finnomo.mw.controller;


import java.time.LocalDate;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.backgroundjobs.MerchantPaymentLinkCronService;
import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.DeletePaymentLinkDTO;
import com.finnomo.mw.dto.GetPaymentLinksDTO;
import com.finnomo.mw.dto.GetTransactionRQDTO;
import com.finnomo.mw.dto.MerchantRQDTO;
import com.finnomo.mw.dto.UpdatePaymentLinkFavouriteRQDTO;
import com.finnomo.mw.service.MerchantPaymentLinkService;

import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping(APIConstants.API_VERSIONING)
public class MerchantPaymentLinkController {
	
	@Autowired
	private MerchantPaymentLinkService merchantPaymentLinkService;
	
	@Autowired
	private MerchantPaymentLinkCronService merchantPaymentLinkCronService;
	
	@PostMapping(APIConstants.CREATE_PAYMENT_LINK)
	@ApiOperation(value = "This endpoint allows to generate merchant payment link")
	public ResponseEntity<Object> generateMerchantPaymentLink(
			@Valid @RequestBody MerchantRQDTO paymentDTO,
			HttpServletRequest request) {
		String api = APIConstants.CREATE_PAYMENT_LINK;

		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		return merchantPaymentLinkService.createPaymentLink(api, request, paymentDTO);
	}
	
	@PostMapping(APIConstants.FETCH_PREVIOUS_LINKS)
	@ApiOperation(value = "This endpoint allows to generate merchant payment link")
	public ResponseEntity<Object> fetchPreviousLinks(
			@Valid @RequestBody GetPaymentLinksDTO paymentDTO,
			HttpServletRequest request) {
		String api = APIConstants.FETCH_PREVIOUS_LINKS;

		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		return merchantPaymentLinkService.fetchPreviousLinks(api, request, paymentDTO);
	}
	
	@PostMapping(APIConstants.DELETE_MERCHANT_PAYMENT_LINK)
	@ApiOperation(value = "This endpoint allows to generate merchant payment link")
	public ResponseEntity<Object> deleteMerchantPaymentLink(
			@Valid @RequestBody DeletePaymentLinkDTO paymentDTO,
			HttpServletRequest request) {
		String api = APIConstants.DELETE_MERCHANT_PAYMENT_LINK;

		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		return merchantPaymentLinkService.deletePaymentLinks(api, request, paymentDTO);
	}

	@PostMapping(APIConstants.GET_MERCHANT_PAYMENT_LINK_TRANSACTION_HISTORY)
	@ApiOperation(value = "This endpoint allows to generate merchant payment link")
	public ResponseEntity<Object> getMerchantPaymentLinkTransactionHistory(
			@Valid @RequestBody GetTransactionRQDTO paymentDTO,
			HttpServletRequest request) {
		String api = APIConstants.GET_MERCHANT_PAYMENT_LINK_TRANSACTION_HISTORY;

		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		return merchantPaymentLinkService.getPaymentLinkTransactionHistory(api, request, paymentDTO);
	}
	
	@PostMapping(APIConstants.UPDATE_MERCHANT_PAYMENT_LINK_FAVOURITE)
	@ApiOperation(value = "This endpoint allows to generate merchant payment link")
	public ResponseEntity<Object> updateMerchantPaymentLinkFavourite(
			@Valid @RequestBody UpdatePaymentLinkFavouriteRQDTO paymentDTO,
			HttpServletRequest request) {
		String api = APIConstants.UPDATE_MERCHANT_PAYMENT_LINK_FAVOURITE;

		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		return merchantPaymentLinkService.updateMerchantPaymentLinkFavourite(api, request, paymentDTO);
	}
	
	@GetMapping(APIConstants.DECODE_PAYMENT_CODE)
	@ApiOperation(value = "This endpoint allows to generate merchant payment link")
	public ResponseEntity<Object> decodePaymentCode(
			@RequestParam(name = "s" , required =true) String paymentCode,
			HttpServletRequest request) {
		String api = APIConstants.DECODE_PAYMENT_CODE;

		log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
		return merchantPaymentLinkService.decodePaymentCode(api, request, paymentCode);
	}
	
	@PostMapping(APIConstants.PAYMENT_LINK_EXPIRY)
	@ApiOperation(value = "This endpoint allows to generate merchant payment link")
	public void expirePaymentLink() {
			log.info("Merchant payment link Cron Job ::: Started At {}", LocalDate.now());
			merchantPaymentLinkCronService.expirePaymentLink();
	}
}
