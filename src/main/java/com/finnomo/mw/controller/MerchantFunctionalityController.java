package com.finnomo.mw.controller;

import java.time.LocalDateTime;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.MerchantFunctionalityMapDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.service.MerchantFunctionalityService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.MERCHANT_FUNCTIONALITY)
@Slf4j
public class MerchantFunctionalityController {

    @Autowired
    private MerchantFunctionalityService merchantFunctionalityService;

    @PostMapping(value = APIConstants.UPDATE + APIConstants.SLASH + "{orgId}")
    public ResponseEntity<ResponseDTO> updateMerchantFunctionality(HttpServletRequest request,
            @PathVariable Long orgId,
            @RequestBody MerchantFunctionalityMapDTO functionalities) {
        log.info("updateMerchantFunctionality() started at: {} for orgId: {}, request: {}", LocalDateTime.now(), orgId, functionalities);
        ResponseDTO responseDTO = merchantFunctionalityService.updateMerchantFunctionality(request, orgId, functionalities.getFunctionalities());
        log.info("updateMerchantFunctionality() completed at: {} with response: {}", LocalDateTime.now(), responseDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.OK);
    }

    @GetMapping(value = APIConstants.FETCH + APIConstants.SLASH + "{orgId}")
    public ResponseEntity<ResponseDTO> fetchMerchantFunctionality(HttpServletRequest request,
            @PathVariable Long orgId) {
        log.info("fetchMerchantFunctionality() started at: {} with request: {}", LocalDateTime.now(), orgId);
        ResponseDTO responseDTO = merchantFunctionalityService.fetchMerchantFunctionality(request,
                orgId);
        log.info("fetchMerchantFunctionality() completed at: {} with response: {}", LocalDateTime.now(), responseDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.OK);
    }

}
