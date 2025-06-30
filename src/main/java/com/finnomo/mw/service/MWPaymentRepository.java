//package com.finnomo.mw.service;
//
//import com.finnomo.mw.dto.ResponseDTO;
//import com.finnomo.mw.util.WebClientUtility;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.finnomo.mw.constants.APIConstants;
//import com.finnomo.mw.dto.R2PRequestDto;
//
//@Service
//public class MWPaymentRepository {
//
//
//    @Autowired
//	private WebClientUtility webClient;
//
//    private static final String API_VERSION = APIConstants.API_VERSIONING;
//    private static final String URL = APIConstants.GET_TRANSACTION_BY_ID;
//
//
//    public ResponseDTO getTransactionByIDFromPayment(R2PRequestDto dto) {
//            return webClient.getTransactionByIDFromMwPayment(API_VERSION+URL, dto);
//    }
//}
