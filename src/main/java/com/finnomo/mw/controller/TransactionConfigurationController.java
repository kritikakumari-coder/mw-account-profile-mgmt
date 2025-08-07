package com.finnomo.mw.controller;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.R2PRequestDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionConfigurationDTO;
import com.finnomo.mw.service.ITransactionConfigurationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

import static com.finnomo.mw.constants.ApplicationConstants.TRANSACTION_TYPE;

@Slf4j
@RestController
@RequestMapping(APIConstants.API_VERSIONING)
public class TransactionConfigurationController {

    @Autowired
    ITransactionConfigurationService transactionConfigurationService;

    @PostMapping(APIConstants.TRANSACTION_CONFIGURATION_GET_BY_TYPE)
    public ResponseEntity<Object> findByTransactionType(@Valid @RequestBody R2PRequestDto r2PRequestDto) {
        String api = APIConstants.TRANSACTION_CONFIGURATION_GET_BY_TYPE;
        log.info("calling findByTransactionType() api: {} ", api);
        ResponseDTO response = transactionConfigurationService.findTransactionConfigurationsByType(r2PRequestDto.getTransactionType());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(APIConstants.TRANSACTION_CONFIGURATION_GET_BY_ID)
    public ResponseEntity<Object> findById(@Valid @RequestBody R2PRequestDto r2PRequestDto) {
        String api = APIConstants.TRANSACTION_CONFIGURATION_GET_BY_ID;
        log.info("calling findById() api: {} ", api);
        ResponseDTO response = transactionConfigurationService.findById(r2PRequestDto.getId());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping(APIConstants.TRANSACTION_CONFIGURATION_UPDATE_BY_TYPE)
    public ResponseEntity<Object> updateByType(@Valid @RequestBody TransactionConfigurationDTO transactionConfigurationDTO) {
        String api = APIConstants.TRANSACTION_CONFIGURATION_UPDATE_BY_TYPE;
        log.info("calling updateByType() api: {} ", api);
        ResponseDTO response = transactionConfigurationService.updateTransactionConfigurationsByType(transactionConfigurationDTO);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(APIConstants.TRANSACTION_CONFIGURATION)
    public ResponseEntity<Object> findByTransactionsConfiguration(
            @RequestParam(value = TRANSACTION_TYPE, required = false) String transactionType) {
        String api = APIConstants.TRANSACTION_CONFIGURATION;
        log.info("calling api: {} ", api);
        ResponseDTO response = transactionConfigurationService.findTransactionsConfigurations(transactionType);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}