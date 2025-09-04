package com.finnomo.mw.service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionConfigDTO;
import com.finnomo.mw.model.TransactionConfigurationEntity;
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
        Optional<TransactionConfigurationEntity> transactionByTransactionType = findTransactionByTransactionType(transactionType);
        if (!transactionByTransactionType.isPresent()) {
            log.error(TRANSACTION_CONFIGURATION_NOT_FOUND, transactionType);
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }
        // Building Transaction DTO
        TransactionConfigDTO transactionConfigDTO = getTransactionConfigurationDTO(transactionByTransactionType.get());
        log.info("Transaction Dto when finding transaction configuration by type {} in DB : {}", transactionType, transactionConfigDTO);
        return responseDTOBuilder.build(SUCCESS_CODE, transactionConfigDTO);
    }

    /**
     * This method updates transaction configuration by type. It will be used in BO portal to enable or disable the feature
     *
     * @param transactionConfigDTO
     * @return
     * @author: Faizan Salamat
     */
    @Override
    @Transactional
    public ResponseDTO updateTransactionConfigurationsByType(TransactionConfigDTO transactionConfigDTO) {
        // checking if transaction exists in DB
        Optional<TransactionConfigurationEntity> transactionByTransactionTypeObj = findTransactionByTransactionType(transactionConfigDTO.getTransactionType());
        if (!transactionByTransactionTypeObj.isPresent()) {
            log.error(TRANSACTION_CONFIGURATION_NOT_FOUND, transactionConfigDTO.getTransactionType());
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }

        TransactionConfigurationEntity transactionConfigurationEntity = transactionByTransactionTypeObj.get();
        // Ensure the ID from the original object is retained when creating the updated object
        transactionConfigurationEntity = transactionConfigurationEntity.toBuilder()
                .id(transactionConfigurationEntity.getId())  // Retaining the existing ID
                .expiryDays(transactionConfigDTO.getExpiryDays())
                .transactionType(transactionConfigDTO.getTransactionType())
                .param1(transactionConfigDTO.getParam1())
                .isActive(transactionConfigDTO.getIsActive())
                .requestPerDay(transactionConfigDTO.getRequestPerDay())
                .build();
        TransactionConfigurationEntity updatedTransactionConfigurationEntity = transactionConfigurationRepository.save(transactionConfigurationEntity);
        log.info("Updating Transaction configuration for {} in DB : {}", updatedTransactionConfigurationEntity.getTransactionType(), updatedTransactionConfigurationEntity);
        return responseDTOBuilder.build(SUCCESS_CODE, getTransactionConfigurationDTO(updatedTransactionConfigurationEntity));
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
        Optional<TransactionConfigurationEntity> transactionById = findTransactionById(id);
        if (!transactionById.isPresent()) {
            log.error("Transaction configuration not found for id: {}", id);
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }

        // Building Transaction DTO
        TransactionConfigDTO transactionConfigDTO = getTransactionConfigurationDTO(transactionById.get());
        log.info("Transaction Dto when finding transaction configuration by id {} in DB : {}", id, transactionConfigDTO);
        return responseDTOBuilder.build(SUCCESS_CODE, transactionConfigDTO);
    }

    @Override
    public ResponseDTO findTransactionsConfigurations(String transactionType) {

        if (transactionType != null && !transactionType.isEmpty()) {
            // fetching transaction from DB by type
            Optional<TransactionConfigurationEntity> transactionByTransactionType = findTransactionByTransactionType(transactionType);
            if (!transactionByTransactionType.isPresent()) {
                log.error(TRANSACTION_CONFIGURATION_NOT_FOUND, transactionType);
                return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
            }
            TransactionConfigDTO transactionConfigDTO = getTransactionConfigurationDTO(transactionByTransactionType.get());
            log.info("Transaction Dto when finding transaction configuration for {} in DB : {}", transactionType, transactionConfigDTO);
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, Arrays.asList(transactionConfigDTO));
        }

        // fetching transaction from DB
        List<TransactionConfigurationEntity> allTransactionsConfigurations = transactionConfigurationRepository.findAllTransactionsConfigurations();

        if (allTransactionsConfigurations.isEmpty()) {
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }

        List<TransactionConfigDTO> transactionConfigDTOList = new ArrayList<>();
        allTransactionsConfigurations.forEach(transactionConfigurationEntity -> {
            // Building Transaction DTO
            log.info("Transaction Dto when finding transaction configuration for {} in DB : ", transactionConfigurationEntity.getTransactionType());
            TransactionConfigDTO transactionConfigDTO = getTransactionConfigurationDTO(transactionConfigurationEntity);
            transactionConfigDTOList.add(transactionConfigDTO);
        });

        return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, transactionConfigDTOList);
    }

    private static TransactionConfigDTO getTransactionConfigurationDTO(TransactionConfigurationEntity transactionConfigurationEntity) {
        // Building Transaction DTO
        return TransactionConfigDTO.builder()
                .transactionType(transactionConfigurationEntity.getTransactionType())
                .isActive(transactionConfigurationEntity.getIsActive())
                .expiryDays(transactionConfigurationEntity.getExpiryDays())
                .requestPerDay(transactionConfigurationEntity.getRequestPerDay())
                .param1(transactionConfigurationEntity.getParam1())
                .build();
    }

    /**
     * This is a private helper method to find transaction configuration by type
     *
     * @param transactionType
     * @return
     * @author: Faizan Salamat
     */
    public Optional<TransactionConfigurationEntity> findTransactionByTransactionType(String transactionType) {
        return transactionConfigurationRepository.findByTransactionType(transactionType);
    }

    /**
     * This is a private helper method to find transaction configuration by id
     *
     * @param id
     * @return
     * @author: Faizan Salamat
     */
    public Optional<TransactionConfigurationEntity> findTransactionById(Long id) {
        return transactionConfigurationRepository.findById(id);
    }
}
