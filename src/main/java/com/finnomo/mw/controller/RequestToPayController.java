package com.finnomo.mw.controller;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.R2PRequestMoneyDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.IR2PTransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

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

}
