package com.finnomo.mw.service;

import com.finnomo.mw.dto.*;
import com.finnomo.mw.search.service.SearchUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;

public interface IR2PTransferService extends SearchUserService {
    @Transactional
    ResponseDTO createPaymentLink(String api, HttpServletRequest request, R2PRequestMoneyDto r2PRequestMoneyDto);

    //please create a methot that will check how many request a user can create
    ResponseDTO isValidStatusForR2PRequestCreation(HttpServletRequest request);

    @Transactional
    ResponseDTO updatePaymentLinkStatus(R2PRequestDto r2PRequestDto);

    @Transactional
    ResponseDTO updateTransactionStatus(R2PRequestDto r2PRequestDto);

    ResponseDTO expirePaymentLink();

    ResponseEntity<Object> decodePaymentCode(HttpServletRequest request, R2PRequestDto r2PRequestDto);

    ResponseDTO getAllPaymentLinksByRequesteeId(HttpServletRequest request);

    ResponseDTO getPaymentLinksByPaymentUniqueCode(HttpServletRequest httpServletRequest, R2PRequestLinkInfo r2PRequestLinkInfo);

    ResponseDTO getAllPaymentLinksByRequesteeIdFilter(HttpServletRequest request, PaymentLinkFilterRequest filterRequest);

    ResponseDTO findPaymentLinksByTransactionID(String transactionId);

    ResponseDTO findPaymentLinksByRequestId(Long requestId);
}
