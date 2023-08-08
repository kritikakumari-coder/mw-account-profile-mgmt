package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.dto.TerminalDTO;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.fetch.service.FetchUserService;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.TerminalRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TerminalFetchServiceImpl implements FetchUserService {


	@Autowired
	TerminalRepository terminalRepository;
	@Autowired
	OrganizationDetailsRepository orgDetailRepository;

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData,
			Pageable pageable) {
		Long requestId = 0l;
		try {
			requestId = Utility.getRequestId(request);
			Long customerId = Utility.getCustomerId(request);
			log.info("Fetching terminal details for requestId : {}, org id : {}, and email : {}", requestId, customerId,
					fetchDto.getEmailId());
			OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			OrganizationDetails orgDetail = null;
			if ((customerId != null)) {
				log.info("Fetching admin agent for org_id : {}", customerId);
				orgDetail = orgDetailRepository.findByOrgId(customerId);
			}
			if (orgDetail == null) {
				log.error("No organization found with org id : {}", customerId);
				orgMasterDataObject.setTerminal(null);
				throw new ValidationException(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_FOUND_CODE);
			}

			List<TerminalDTO> terminalDetailList ;
			if ((fetchDto.getTerminalId() != null && !fetchDto.getStoreId().isEmpty())) {
				terminalDetailList = terminalRepository
						.findAllByParentOrganizationIdAndTerminalId(customerId, fetchDto.getTerminalId());
				terminalDetailList = filterTerminalListForStoreId(fetchDto.getStoreId(), terminalDetailList);
			} else if (fetchDto.getTerminalId() != null) {
				terminalDetailList = terminalRepository
						.findAllByParentOrganizationIdAndTerminalId(customerId, fetchDto.getTerminalId());
			} else if (CollectionUtils.isNotEmpty(fetchDto.getStoreId())) {
				terminalDetailList = terminalRepository.findAllByParentOrganizationId(customerId);
				terminalDetailList = filterTerminalListForStoreId(fetchDto.getStoreId(), terminalDetailList);
			}else if (CollectionUtils.isEmpty(fetchDto.getStoreId()) && StringUtils.isBlank(fetchDto.getOrganizationId())
					&& fetchDto.getTerminalId()==null ) {
				terminalDetailList = terminalRepository.findNonDeletedTerminals(pageable);
			}
			else {
				terminalDetailList = terminalRepository.findAllByParentOrganizationId(customerId);
			}
			orgMasterDataObject.setTerminal(terminalDetailList);
		} catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getMessage());
		}
	}
	
	private List<TerminalDTO> filterTerminalListForStoreId(List<String> storeId, List<TerminalDTO> terminalDetailList) {
	    List<TerminalDTO> filteredList = new ArrayList<>();	    
	    for (TerminalDTO terminal : terminalDetailList) {
	        if (storeId.contains(terminal.getStoreId().toString())) {
	            filteredList.add(terminal);
	        }
	    }
	    return filteredList;
	}


}
