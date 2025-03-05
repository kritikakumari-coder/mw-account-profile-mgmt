package com.finnomo.mw.service;

import com.finnomo.mw.dto.R2PRequestMoneyDto;
import com.finnomo.mw.dto.ResponseDTO;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;

public interface IR2PTransferService {
    @Transactional
    ResponseDTO createPaymentLink(String api, HttpServletRequest request, R2PRequestMoneyDto r2PRequestMoneyDto);

    @Transactional
    ResponseDTO updatePaymentLinkStatus(String status, String paymentUniqueCode);

    void expirePaymentLink();
}
