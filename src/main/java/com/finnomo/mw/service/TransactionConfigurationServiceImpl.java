package com.finnomo.mw.service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionConfigurationDTO;
import com.finnomo.mw.model.TransactionConfiguration;
import com.finnomo.mw.repo.TransactionConfigurationRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.webjars.NotFoundException;

import java.util.ArrayList;
import java.util.List;

import static com.finnomo.mw.constants.ResponseCodeConstant.SUCCESS_CODE;

@Slf4j
@Service
public class TransactionConfigurationServiceImpl implements ITransactionConfigurationService {


    @Autowired
    TransactionConfigurationRepository transactionConfigurationRepository;

    @Autowired
    private ResponseDTOBuilder responseDTOBuilder;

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

        // Ensure the ID from the original object is retained when creating the updated object
        transactionConfiguration = transactionConfiguration.toBuilder()
                .id(transactionConfiguration.getId())  // Retaining the existing ID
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
                .param1(transactionConfiguration.getParam1())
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

    @Override
    public ResponseDTO findTransactionsConfigurations() {
        // fetching transaction from DB
        List<TransactionConfiguration> allTransactionsConfigurations = transactionConfigurationRepository.findAllTransactionsConfigurations();

        if(allTransactionsConfigurations .isEmpty()){
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }

        List<TransactionConfigurationDTO> transactionConfigurationDTOList = new ArrayList<>();
        allTransactionsConfigurations.forEach(transactionConfiguration -> {
            // Building Transaction DTO
            log.info("Transaction Dto when finding transaction configuration for {} in DB : ", transactionConfiguration.getTransactionType());
            TransactionConfigurationDTO transactionConfigurationDTO = TransactionConfigurationDTO.builder()
                    .transactionType(transactionConfiguration.getTransactionType())
                    .isActive(transactionConfiguration.getIsActive())
                    .expiryDays(transactionConfiguration.getExpiryDays())
                    .requestPerDay(transactionConfiguration.getRequestPerDay())
                    .param1(transactionConfiguration.getParam1())
                    .build();
            transactionConfigurationDTOList.add(transactionConfigurationDTO);
        });

        return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, transactionConfigurationDTOList);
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
