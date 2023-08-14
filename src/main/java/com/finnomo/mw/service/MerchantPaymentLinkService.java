package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.DeletePaymentLinkDTO;
import com.finnomo.mw.dto.GetPaymentLinksDTO;
import com.finnomo.mw.dto.GetTransactionRQDTO;
import com.finnomo.mw.dto.MerchantPaymentLinkDTO;
import com.finnomo.mw.dto.MerchantPaymentLinkResponseDAO;
import com.finnomo.mw.dto.MerchantRQDTO;
import com.finnomo.mw.dto.UpdatePaymentLinkFavouriteRQDTO;



@Service
public interface MerchantPaymentLinkService {

	ResponseEntity<Object> createPaymentLink(String api, HttpServletRequest req, MerchantRQDTO paymentDTO);

	String generatePaymentCode();

	ResponseEntity<Object> fetchPreviousLinks(String api, HttpServletRequest request,
			GetPaymentLinksDTO getPaymentLinksDTO);

	MerchantPaymentLinkResponseDAO createLinkObject(MerchantPaymentLinkDTO favPaymentLinks);

	ResponseEntity<Object> deletePaymentLinks(String api, HttpServletRequest request,
			@Valid DeletePaymentLinkDTO paymentDTO);

	List<MerchantPaymentLinkResponseDAO> getPaymentLinkList(List<MerchantPaymentLinkDTO> paymentModel);

	ResponseEntity<Object> getPaymentLinkTransactionHistory(String api, HttpServletRequest request,
			GetTransactionRQDTO paymentDTO);

	ResponseEntity<Object> updateMerchantPaymentLinkFavourite(String api, HttpServletRequest request,
			UpdatePaymentLinkFavouriteRQDTO paymentDTO);


	String generatePaymentLink(String paymentCode, HttpServletRequest req);

	List<MerchantPaymentLinkResponseDAO> fetchPaymentLinkByComment(String api, HttpServletRequest request,
			GetPaymentLinksDTO paymentDTO);
	
	ResponseEntity<Object> decodePaymentCode(String api, HttpServletRequest request, String paymentCode);
	
}