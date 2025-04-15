package com.finnomo.mw.service;

import com.finnomo.mw.dto.PaymentLinkFilterRequest;
import com.finnomo.mw.dto.R2PRequestDto;
import com.finnomo.mw.dto.R2PRequestMoneyDto;
import com.finnomo.mw.dto.ResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;

public interface IR2PTransferService {
    @Transactional
    ResponseDTO createPaymentLink(String api, HttpServletRequest request, R2PRequestMoneyDto r2PRequestMoneyDto);

    //please create a methot that will check how many request a user can create
    ResponseDTO isValidStatusForR2PRequestCreation(HttpServletRequest request);

    @Transactional
    ResponseDTO updatePaymentLinkStatus(R2PRequestDto r2PRequestDto);

    ResponseDTO expirePaymentLink();

    ResponseEntity<Object> decodePaymentCode(HttpServletRequest request, R2PRequestDto r2PRequestDto);

    ResponseDTO getAllPaymentLinksByRequesteeId(HttpServletRequest request);


    ResponseDTO getAllPaymentLinksByRequesteeIdFilter(HttpServletRequest request, PaymentLinkFilterRequest filterRequest);
}
