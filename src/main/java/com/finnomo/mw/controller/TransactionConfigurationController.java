package com.finnomo.mw.controller;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionConfigurationDTO;
import com.finnomo.mw.service.ITransactionConfigurationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping(APIConstants.API_VERSIONING)
public class TransactionConfigurationController {

    @Autowired
    ITransactionConfigurationService transactionConfigurationService;

    @GetMapping(APIConstants.TRANSACTION_CONFIGURATION_GET_BY_TYPE)
    public ResponseEntity<Object> findByTransactionType(@RequestParam("transactionType") String transactionType) {
        String api = APIConstants.TRANSACTION_CONFIGURATION_GET_BY_TYPE;
        log.info("calling findByTransactionType() api: {} ", api);
        ResponseDTO response = transactionConfigurationService.findTransactionConfigurationsByType(transactionType);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(APIConstants.TRANSACTION_CONFIGURATION_GET_BY_ID)
    public ResponseEntity<Object> findById(@RequestParam("id") Long id) {
        String api = APIConstants.TRANSACTION_CONFIGURATION_GET_BY_ID;
        log.info("calling findById() api: {} ", api);
        ResponseDTO response = transactionConfigurationService.findById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping(APIConstants.TRANSACTION_CONFIGURATION_UPDATE_BY_TYPE)
    public ResponseEntity<Object> updateByType(@RequestBody TransactionConfigurationDTO transactionConfigurationDTO) {
        String api = APIConstants.TRANSACTION_CONFIGURATION_UPDATE_BY_TYPE;
        log.info("calling updateByType() api: {} ", api);
        ResponseDTO response = transactionConfigurationService.updateTransactionConfigurationsByType(transactionConfigurationDTO);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
