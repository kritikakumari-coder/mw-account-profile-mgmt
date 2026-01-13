package com.finnomo.mw.service.impl;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.MerchantFunctionality;
import com.finnomo.mw.repo.MerchantFunctionalityRepository;
import com.finnomo.mw.service.MerchantFunctionalityService;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MerchantFunctionalityServiceImpl implements MerchantFunctionalityService {

    @Autowired
    private MerchantFunctionalityRepository merchantFunctionalityRepository;

    @Autowired
    private ResponseDTOBuilder responseDTOBuilder;

    @Override
    @Transactional
    public ResponseDTO updateMerchantFunctionality(HttpServletRequest request, Long orgId,
            Map<String, Boolean> functionalities) {
        log.info("updateMerchantFunctionality() started at: {} for orgId: {}, payload: {}", LocalDateTime.now(), orgId,
                functionalities);
        Long agentId = Utility.getAgentId(request);
        log.info("agentId: {} for orgId: {}", agentId, orgId);
        if (orgId == null || functionalities == null || functionalities.isEmpty()) {
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
        }

        // Replace-all semantics: delete existing rows for this org and insert provided
        // set
        merchantFunctionalityRepository.deleteByOrgId(orgId);

        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        List<MerchantFunctionality> toSaveList = new ArrayList<>(functionalities.size());
        for (Map.Entry<String, Boolean> entry : functionalities.entrySet()) {
            String functionality = entry.getKey();
            if (functionality == null) {
                continue;
            }
            Boolean isEnabled = entry.getValue();
            MerchantFunctionality toSave = MerchantFunctionality.builder()
                    .orgId(orgId)
                    .functionality(functionality)
                    .isEnabled(isEnabled)
                    .updatedBy(agentId == null ? null : agentId.toString())
                    .updatedAt(now)
                    .build();
            toSaveList.add(toSave);
        }
        merchantFunctionalityRepository.saveAll(toSaveList);

        log.info("updateMerchantFunctionality() completed at: {} for orgId: {}", LocalDateTime.now(), orgId);
        return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
    }

    @Override
    public ResponseDTO fetchMerchantFunctionality(HttpServletRequest request, Long orgId) {
        log.info("fetchMerchantFunctionality() started at: {} with request: {}", LocalDateTime.now(), orgId);
        if (orgId == null) {
            return responseDTOBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
        }
        // existing for this org
        List<MerchantFunctionality> orgFunctionalityList = merchantFunctionalityRepository.findByOrgId(orgId);
        if (CollectionUtils.isEmpty(orgFunctionalityList)) {
            log.info("no data found for orgId: {}", orgId);
            return responseDTOBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }
        log.info("orgFunctionalityList found with id: {} and size: {}", orgId, orgFunctionalityList.size());
        Map<String, Boolean> result = new HashMap<>();
        // include existing ones
        for (MerchantFunctionality mf : orgFunctionalityList) {
            result.put(mf.getFunctionality(), mf.getIsEnabled() == null ? false : mf.getIsEnabled());
        }
        log.info("fetchMerchantFunctionality() completed at: {} for orgId: {}", LocalDateTime.now(), orgId);
        return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE, result);
    }

}
