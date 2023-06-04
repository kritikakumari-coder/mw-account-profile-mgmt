package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.dto.TerminalDTO;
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
			}

			List<TerminalDTO> terminalDetailList ;
			if ((orgDetail != null && fetchDto.getTerminalId() != null && !fetchDto.getStoreId().isEmpty())) {
				log.info("Fetching admin agent for org email : {} , notification email: {}", fetchDto.getEmailId(),
						orgDetail.getNotificationEmail());
				terminalDetailList = terminalRepository.findAllByTerminalIdAndStoreIdAndParentOrganizationId(
						fetchDto.getTerminalId(), fetchDto.getStoreId(), customerId);
			} else if (orgDetail != null && fetchDto.getTerminalId() != null) {
				terminalDetailList = terminalRepository
						.findAllByParentOrganizationIdAndTerminalId(fetchDto.getTerminalId(), customerId);
			} else if (orgDetail != null && !fetchDto.getStoreId().isEmpty()) {
				terminalDetailList = terminalRepository.findAllByParentOrganizationIdAndStoreId(fetchDto.getTerminalId(),
						fetchDto.getStoreId());
			} else {
				terminalDetailList = terminalRepository.findAllByParentOrganizationId(customerId);
			}
			orgMasterDataObject.setTerminal(terminalDetailList);
		} catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getMessage());
		}
	}

}
