package com.finnomo.mw.service;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionConfigurationDTO;
import com.finnomo.mw.model.TransactionConfiguration;
import com.finnomo.mw.repo.TransactionConfigurationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.webjars.NotFoundException;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Slf4j
@Service
public class TransactionConfigurationServiceImpl implements ITransactionConfigurationService {


    @Autowired
    TransactionConfigurationRepository transactionConfigurationRepository;

    @PersistenceContext
    private EntityManager entityManager;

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
                .transactionType(transactionConfiguration.getTransactionType())
                .isActive(transactionConfiguration.getIsActive())
                .build();
        log.info("Transaction Dto when finding transaction configuration by type {} in DB : {}", transactionType, transactionConfigurationDTO);
        // Setting Transaction response
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setData(transactionConfigurationDTO);
        responseDTO.setMessage("Success!");
        responseDTO.setStatusCode(200);

        return responseDTO;
    }

    /**
     * This method updates transaction configuration by type. It will be used in BO portal to enable or disable the feature
     *
     * @param transactionType
     * @return
     * @author: Faizan Salamat
     */
    @Override
    @Transactional
    public ResponseDTO updateTransactionConfigurationsByType(String transactionType, boolean isActive) {
        // checking if transaction exists in DB
        findTransactionByTransactionType(transactionType);
        int result = transactionConfigurationRepository.updateIsActiveByTransactionType(isActive, transactionType);
        entityManager.flush();  // Ensures changes are immediately flushed to the database
        log.info("Updating Transaction configuration for {} in DB : {}", transactionType, result);
        ResponseDTO responseDTO = new ResponseDTO();

        // when record is updated
        if (result > 0) {
            responseDTO.setMessage("Success!");
            responseDTO.setStatusCode(200);
            log.info("ResponseDto returned if successfully updated transaction configuration : {}", responseDTO);
            return responseDTO;
        }
        // in case no result is modified.
        responseDTO.setMessage("Record not updated!");
        responseDTO.setStatusCode(200);
        log.info("ResponseDto returned if no transaction found : {}", responseDTO);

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
                .updateTimestamp(transactionConfiguration.getUpdateTimestamp())
                .build();
        log.info("Transaction Dto when finding transaction configuration by id {} in DB : {}", id, transactionConfigurationDTO);

        // Setting Transaction response
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setData(transactionConfigurationDTO);
        responseDTO.setMessage("Success!");
        responseDTO.setStatusCode(200);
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
    private TransactionConfiguration findTransactionByTransactionType(String transactionType) {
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
    private TransactionConfiguration findTransactionById(Long id) {
        // fetching transaction from DB
        TransactionConfiguration transactionConfiguration = transactionConfigurationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction Not Found"));
        log.info("fetching transactionConfiguration from DB by id : {}", transactionConfiguration);
        return transactionConfiguration;
    }
}
