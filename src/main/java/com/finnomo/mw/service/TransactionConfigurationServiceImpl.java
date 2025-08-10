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
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.finnomo.mw.constants.ApplicationConstants.TRANSACTION_CONFIGURATION_NOT_FOUND;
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
        Optional<TransactionConfiguration> transactionByTransactionType = findTransactionByTransactionType(transactionType);
        if (!transactionByTransactionType.isPresent()) {
            log.error(TRANSACTION_CONFIGURATION_NOT_FOUND, transactionType);
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }
        // Building Transaction DTO
        TransactionConfigurationDTO transactionConfigurationDTO = getTransactionConfigurationDTO(transactionByTransactionType.get());
        log.info("Transaction Dto when finding transaction configuration by type {} in DB : {}", transactionType, transactionConfigurationDTO);
        return responseDTOBuilder.build(SUCCESS_CODE, transactionConfigurationDTO);
    }

    /**
     * This method updates transaction configuration by type. It will be used in BO portal to enable or disable the feature
     *
     * @param transactionConfigurationDTO
     * @return
     * @author: Faizan Salamat
     */
    @Override
    @Transactional
    public ResponseDTO updateTransactionConfigurationsByType(TransactionConfigurationDTO transactionConfigurationDTO) {
        // checking if transaction exists in DB
        Optional<TransactionConfiguration> transactionByTransactionTypeObj = findTransactionByTransactionType(transactionConfigurationDTO.getTransactionType());
        if (!transactionByTransactionTypeObj.isPresent()) {
            log.error(TRANSACTION_CONFIGURATION_NOT_FOUND, transactionConfigurationDTO.getTransactionType());
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }

        TransactionConfiguration transactionConfiguration = transactionByTransactionTypeObj.get();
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
        return responseDTOBuilder.build(SUCCESS_CODE, getTransactionConfigurationDTO(updatedTransactionConfiguration));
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
        Optional<TransactionConfiguration> transactionById = findTransactionById(id);
        if (!transactionById.isPresent()) {
            log.error("Transaction configuration not found for id: {}", id);
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }

        // Building Transaction DTO
        TransactionConfigurationDTO transactionConfigurationDTO = getTransactionConfigurationDTO(transactionById.get());
        log.info("Transaction Dto when finding transaction configuration by id {} in DB : {}", id, transactionConfigurationDTO);
        return responseDTOBuilder.build(SUCCESS_CODE, transactionConfigurationDTO);
    }

    @Override
    public ResponseDTO findTransactionsConfigurations(String transactionType) {

        if (transactionType != null && !transactionType.isEmpty()) {
            // fetching transaction from DB by type
            Optional<TransactionConfiguration> transactionByTransactionType = findTransactionByTransactionType(transactionType);
            if (!transactionByTransactionType.isPresent()) {
                log.error(TRANSACTION_CONFIGURATION_NOT_FOUND, transactionType);
                return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
            }
            TransactionConfigurationDTO transactionConfigurationDTO = getTransactionConfigurationDTO(transactionByTransactionType.get());
            log.info("Transaction Dto when finding transaction configuration for {} in DB : {}", transactionType, transactionConfigurationDTO);
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, Arrays.asList(transactionConfigurationDTO));
        }

        // fetching transaction from DB
        List<TransactionConfiguration> allTransactionsConfigurations = transactionConfigurationRepository.findAllTransactionsConfigurations();

        if (allTransactionsConfigurations.isEmpty()) {
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }

        List<TransactionConfigurationDTO> transactionConfigurationDTOList = new ArrayList<>();
        allTransactionsConfigurations.forEach(transactionConfiguration -> {
            // Building Transaction DTO
            log.info("Transaction Dto when finding transaction configuration for {} in DB : ", transactionConfiguration.getTransactionType());
            TransactionConfigurationDTO transactionConfigurationDTO = getTransactionConfigurationDTO(transactionConfiguration);
            transactionConfigurationDTOList.add(transactionConfigurationDTO);
        });

        return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, transactionConfigurationDTOList);
    }

    private static TransactionConfigurationDTO getTransactionConfigurationDTO(TransactionConfiguration transactionConfiguration) {
        // Building Transaction DTO
        return TransactionConfigurationDTO.builder()
                .transactionType(transactionConfiguration.getTransactionType())
                .isActive(transactionConfiguration.getIsActive())
                .expiryDays(transactionConfiguration.getExpiryDays())
                .requestPerDay(transactionConfiguration.getRequestPerDay())
                .param1(transactionConfiguration.getParam1())
                .build();
    }

    /**
     * This is a private helper method to find transaction configuration by type
     *
     * @param transactionType
     * @return
     * @author: Faizan Salamat
     */
    public Optional<TransactionConfiguration> findTransactionByTransactionType(String transactionType) {
        return transactionConfigurationRepository.findByTransactionType(transactionType);
    }

    /**
     * This is a private helper method to find transaction configuration by id
     *
     * @param id
     * @return
     * @author: Faizan Salamat
     */
    public Optional<TransactionConfiguration> findTransactionById(Long id) {
        return transactionConfigurationRepository.findById(id);
    }
}
