package com.finnomo.mw.service;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionConfigurationDTO;
import com.finnomo.mw.model.TransactionConfiguration;
import com.finnomo.mw.repo.TransactionConfigurationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.webjars.NotFoundException;

import static com.finnomo.mw.constants.ResponseCodeConstant.SUCCESS_CODE;

@Slf4j
@Service
public class TransactionConfigurationServiceImpl implements ITransactionConfigurationService {


    @Autowired
    TransactionConfigurationRepository transactionConfigurationRepository;

    /**
     * This method finds transaction configuration by type. It will be used in BO portal.
     *
     * @param transactionType
     * @return
     * @author: Faizan Salamat
     */
    @Override
    public ResponseDTO findTransactionConfigurationsByType(String transactionType) {
        // fetching transaction from DB
        TransactionConfiguration transactionConfiguration = findTransactionByTransactionType(transactionType);
        // Building Transaction DTO
        TransactionConfigurationDTO transactionConfigurationDTO = TransactionConfigurationDTO.builder()
                .id(transactionConfiguration.getId())
                .updateTimestamp(transactionConfiguration.getUpdateTimestamp())
                .createdTime(transactionConfiguration.getCreatedTime())
                .param1(transactionConfiguration.getParam1())
                .transactionType(transactionConfiguration.getTransactionType())
                .isActive(transactionConfiguration.getIsActive())
                .expiryDays(transactionConfiguration.getExpiryDays())
                .requestPerDay(transactionConfiguration.getRequestPerDay())
                .build();
        log.info("Transaction Dto when finding transaction configuration by type {} in DB : {}", transactionType, transactionConfigurationDTO);
        // Setting Transaction response
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setData(transactionConfigurationDTO);
        responseDTO.setMessage("Success!");
        responseDTO.setStatusCode(SUCCESS_CODE);

        return responseDTO;
    }

    /**
     * This method updates transaction configuration by type. It will be used in BO portal to enable or disable the feature
     *
     * @param transactionConfigurationDTO
     * @return
     * @author: Faizan Salamat
     */
    @Override
    public ResponseDTO updateTransactionConfigurationsByType(TransactionConfigurationDTO transactionConfigurationDTO) {
        // checking if transaction exists in DB
        TransactionConfiguration transactionConfiguration = findTransactionByTransactionType(transactionConfigurationDTO.getTransactionType());

        transactionConfiguration.toBuilder()
                .expiryDays(transactionConfigurationDTO.getExpiryDays())
                .transactionType(transactionConfigurationDTO.getTransactionType())
                .param1(transactionConfigurationDTO.getParam1())
                .isActive(transactionConfigurationDTO.getIsActive())
                .requestPerDay(transactionConfigurationDTO.getRequestPerDay())
                .build();
        TransactionConfiguration updatedTransactionConfiguration = transactionConfigurationRepository.save(transactionConfiguration);
        log.info("Updating Transaction configuration for {} in DB : {}", updatedTransactionConfiguration.getTransactionType(), updatedTransactionConfiguration);
        ResponseDTO responseDTO = new ResponseDTO();

        // when record is updated
        responseDTO.setMessage("Success!");
        responseDTO.setStatusCode(SUCCESS_CODE);
        responseDTO.setData(updatedTransactionConfiguration);
        log.info("ResponseDto returned if successfully updated transaction configuration : {}", responseDTO);
        return responseDTO;
    }


    /**
     * This method finds transaction configuration by id. It will be used in BO portal.
     *
     * @param id
     * @return
     * @author: Faizan Salamat
     */

    @Override
    public ResponseDTO findById(Long id) {
        // fetching transaction from DB
        TransactionConfiguration transactionConfiguration = findTransactionById(id);
        // Building Transaction DTO
        TransactionConfigurationDTO transactionConfigurationDTO = TransactionConfigurationDTO.builder()
                .isActive(transactionConfiguration.getIsActive())
                .transactionType(transactionConfiguration.getTransactionType())
                .id(transactionConfiguration.getId())
                .createdTime(transactionConfiguration.getCreatedTime())
                .param1(transactionConfiguration.getParam1())
                .updateTimestamp(transactionConfiguration.getUpdateTimestamp())
                .expiryDays(transactionConfiguration.getExpiryDays())
                .requestPerDay(transactionConfiguration.getRequestPerDay())
                .build();
        log.info("Transaction Dto when finding transaction configuration by id {} in DB : {}", id, transactionConfigurationDTO);

        // Setting Transaction response
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setData(transactionConfigurationDTO);
        responseDTO.setMessage("Success!");
        responseDTO.setStatusCode(SUCCESS_CODE);
        log.info("ResponseDto transaction configuration get by id : {}", responseDTO);

        return responseDTO;
    }

    /**
     * This is a private helper method to find transaction configuration by type
     *
     * @param transactionType
     * @return
     * @author: Faizan Salamat
     */
    public TransactionConfiguration findTransactionByTransactionType(String transactionType) {
        // fetching transaction from DB
        TransactionConfiguration transactionConfiguration = transactionConfigurationRepository.findByTransactionType(transactionType)
                .orElseThrow(() -> new NotFoundException("Transaction Not Found"));
        log.info("fetching transactionConfiguration from DB By type: {}", transactionConfiguration);
        return transactionConfiguration;
    }

    /**
     * This is a private helper method to find transaction configuration by id
     *
     * @param id
     * @return
     * @author: Faizan Salamat
     */
    public TransactionConfiguration findTransactionById(Long id) {
        // fetching transaction from DB
        TransactionConfiguration transactionConfiguration = transactionConfigurationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction Not Found"));
        log.info("fetching transactionConfiguration from DB by id : {}", transactionConfiguration);
        return transactionConfiguration;
    }
}
