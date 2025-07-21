package com.finnomo.mw.controller;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.*;
import com.finnomo.mw.service.IR2PTransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping(APIConstants.API_VERSIONING)
public class RequestToPayController {

    @Autowired
    IR2PTransferService r2PTransferService;

    @PostMapping(APIConstants.GENERATE_R2P_PAYMENT_LINK)
    public ResponseEntity<Object> createPaymentLink(@RequestBody R2PRequestMoneyDto requestMoneyDto, HttpServletRequest request) {
        String api = APIConstants.GENERATE_R2P_PAYMENT_LINK;
        log.info("create r2p payment link");
        ResponseDTO response = r2PTransferService.createPaymentLink(api, request, requestMoneyDto);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(APIConstants.UPDATE_R2P_PAYMENT_LINK_STATUS)
    public ResponseEntity<Object> updatePaymentLinkStatus(@RequestBody R2PRequestDto r2PRequestDto) {
        String api = APIConstants.UPDATE_R2P_PAYMENT_LINK_STATUS;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        log.info("update r2p payment link status, r2PRequestDto from controller : {}", r2PRequestDto);
        ResponseDTO response = r2PTransferService.updatePaymentLinkStatus(r2PRequestDto);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(APIConstants.UPDATE_TRANSACTION_STATUS_IN_R2P)
    public ResponseEntity<Object> updateTransactionStatusInR2P(@RequestBody R2PRequestDto r2PRequestDto) {
        String api = APIConstants.UPDATE_TRANSACTION_STATUS_IN_R2P;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        log.info("update transaction status in r2p payment link, RequestDto from controller : {}", r2PRequestDto);
        ResponseDTO response = r2PTransferService.updateTransactionStatus(r2PRequestDto);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(APIConstants.R2P_DECODE_PAYMENT_LINK)
    public ResponseEntity<Object> decodePaymentLink(HttpServletRequest request, @RequestBody R2PRequestDto r2PRequestDto) {
        String api = APIConstants.R2P_DECODE_PAYMENT_LINK;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        log.info("decode r2p payment link");
        return r2PTransferService.decodePaymentCode(request, r2PRequestDto);
    }

    @PostMapping(APIConstants.R2P_GET_ALL_PAYMENT_LINKS_BY_CUSTOMER_ID)
    public ResponseEntity<Object> getAllPaymentLinksByCustomerId(HttpServletRequest request) {
        String api = APIConstants.R2P_GET_ALL_PAYMENT_LINKS_BY_CUSTOMER_ID;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        log.info("get r2p payment links by customer ID with statuses");
        ResponseDTO response = r2PTransferService.getAllPaymentLinksByRequesteeId(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PostMapping(APIConstants.R2P_GET_ALL_PAYMENT_LINKS_BY_PAYMENT_UNIQUE_CODE)
    public ResponseEntity<Object> getAllPaymentLinksByPaymentUniqueCode(HttpServletRequest request,
                                                                        @RequestBody R2PRequestLinkInfo r2PRequestDto) {
        String api = APIConstants.R2P_GET_ALL_PAYMENT_LINKS_BY_PAYMENT_UNIQUE_CODE;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        log.info("get r2p payment links by Payment Unique Code with");
        ResponseDTO response = r2PTransferService.getPaymentLinksByPaymentUniqueCode(request,r2PRequestDto);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PostMapping(APIConstants.R2P_GET_ALL_PAYMENT_LINKS_BY_CUSTOMER_ID_FILTER)
    public ResponseEntity<Object> getAllPaymentLinksByCustomerIdFilter(HttpServletRequest request,
                                                                       @Valid @RequestBody PaymentLinkFilterRequest filterRequest) {
        String api = APIConstants.R2P_GET_ALL_PAYMENT_LINKS_BY_CUSTOMER_ID_FILTER;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        ResponseDTO response = r2PTransferService.getAllPaymentLinksByRequesteeIdFilter(request,filterRequest);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(APIConstants.R2P_PAYMENT_LINK_CREATION_STATUS)
    public ResponseEntity<Object> r2pPaymentLinkCreationStatus(HttpServletRequest request) {
        String api = APIConstants.R2P_PAYMENT_LINK_CREATION_STATUS;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        ResponseDTO response = r2PTransferService.isValidStatusForR2PRequestCreation(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(APIConstants.R2P_EXPIRE_PAYMENT_LINK)
    public ResponseEntity<Object> expirePaymentLinks() {
        String api = APIConstants.R2P_EXPIRE_PAYMENT_LINK;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        ResponseDTO response = r2PTransferService.expirePaymentLink();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(APIConstants.R2P_PAYMENT_LINK_BY_TRANSACTION_ID)
    public ResponseEntity<Object> r2pPaymentLinkByTransactionId(HttpServletRequest request, @RequestParam("transactionId") String transactionID) {
        String api = APIConstants.R2P_PAYMENT_LINK_BY_TRANSACTION_ID;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        ResponseDTO response = r2PTransferService.findPaymentLinksByTransactionID(transactionID);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    @GetMapping(APIConstants.R2P_PAYMENT_LINK_BY_REQUEST_ID)
    public ResponseEntity<Object> r2pPaymentLinkByRequestId(HttpServletRequest request, @RequestParam("requestId") Long requestId) {
        String api = APIConstants.R2P_PAYMENT_LINK_BY_REQUEST_ID;
        log.info(ApplicationConstants.LOG_PREFIX, api, null, null);
        ResponseDTO response = r2PTransferService.findPaymentLinksByRequestId(requestId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
