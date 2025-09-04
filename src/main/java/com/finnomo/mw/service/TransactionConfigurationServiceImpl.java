package com.finnomo.mw.service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TransactionConfigDTO;
import com.finnomo.mw.model.TransactionConfigEntity;
import com.finnomo.mw.repo.TransactionConfigRepository;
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
    TransactionConfigRepository transactionConfigRepository;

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
        Optional<TransactionConfigEntity> transactionByTransactionType = findTransactionByTransactionType(transactionType);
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
        Optional<TransactionConfigEntity> transactionByTransactionTypeObj = findTransactionByTransactionType(transactionConfigDTO.getTransactionType());
        if (!transactionByTransactionTypeObj.isPresent()) {
            log.error(TRANSACTION_CONFIGURATION_NOT_FOUND, transactionConfigDTO.getTransactionType());
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }

        TransactionConfigEntity transactionConfigEntity = transactionByTransactionTypeObj.get();
        // Ensure the ID from the original object is retained when creating the updated object
        transactionConfigEntity = transactionConfigEntity.toBuilder()
                .id(transactionConfigEntity.getId())  // Retaining the existing ID
                .expiryDays(transactionConfigDTO.getExpiryDays())
                .transactionType(transactionConfigDTO.getTransactionType())
                .param1(transactionConfigDTO.getParam1())
                .isActive(transactionConfigDTO.getIsActive())
                .requestPerDay(transactionConfigDTO.getRequestPerDay())
                .build();
        TransactionConfigEntity updatedTransactionConfigEntity = transactionConfigRepository.save(transactionConfigEntity);
        log.info("Updating Transaction configuration for {} in DB : {}", updatedTransactionConfigEntity.getTransactionType(), updatedTransactionConfigEntity);
        return responseDTOBuilder.build(SUCCESS_CODE, getTransactionConfigurationDTO(updatedTransactionConfigEntity));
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
        Optional<TransactionConfigEntity> transactionById = findTransactionById(id);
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
            Optional<TransactionConfigEntity> transactionByTransactionType = findTransactionByTransactionType(transactionType);
            if (!transactionByTransactionType.isPresent()) {
                log.error(TRANSACTION_CONFIGURATION_NOT_FOUND, transactionType);
                return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
            }
            TransactionConfigDTO transactionConfigDTO = getTransactionConfigurationDTO(transactionByTransactionType.get());
            log.info("Transaction Dto when finding transaction configuration for {} in DB : {}", transactionType, transactionConfigDTO);
            return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, Arrays.asList(transactionConfigDTO));
        }

        // fetching transaction from DB
        List<TransactionConfigEntity> allTransactionsConfigurations = transactionConfigRepository.findAllTransactionsConfigurations();

        if (allTransactionsConfigurations.isEmpty()) {
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }

        List<TransactionConfigDTO> transactionConfigDTOList = new ArrayList<>();
        allTransactionsConfigurations.forEach(transactionConfigEntity -> {
            // Building Transaction DTO
            log.info("Transaction Dto when finding transaction configuration for {} in DB : ", transactionConfigEntity.getTransactionType());
            TransactionConfigDTO transactionConfigDTO = getTransactionConfigurationDTO(transactionConfigEntity);
            transactionConfigDTOList.add(transactionConfigDTO);
        });

        return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, transactionConfigDTOList);
    }

    private static TransactionConfigDTO getTransactionConfigurationDTO(TransactionConfigEntity transactionConfigEntity) {
        // Building Transaction DTO
        return TransactionConfigDTO.builder()
                .transactionType(transactionConfigEntity.getTransactionType())
                .isActive(transactionConfigEntity.getIsActive())
                .expiryDays(transactionConfigEntity.getExpiryDays())
                .requestPerDay(transactionConfigEntity.getRequestPerDay())
                .param1(transactionConfigEntity.getParam1())
                .build();
    }

    /**
     * This is a private helper method to find transaction configuration by type
     *
     * @param transactionType
     * @return
     * @author: Faizan Salamat
     */
    public Optional<TransactionConfigEntity> findTransactionByTransactionType(String transactionType) {
        return transactionConfigRepository.findByTransactionType(transactionType);
    }

    /**
     * This is a private helper method to find transaction configuration by id
     *
     * @param id
     * @return
     * @author: Faizan Salamat
     */
    public Optional<TransactionConfigEntity> findTransactionById(Long id) {
        return transactionConfigRepository.findById(id);
    }
}
