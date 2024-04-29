package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TerminalDTO;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.fetch.service.FetchUserService;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.TerminalRepository;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TerminalFetchServiceImpl implements FetchUserService {

	@Autowired
	TerminalRepository terminalRepository;
	@Autowired
	OrganizationDetailsRepository orgDetailRepository;
	@Autowired
	private WebClientUtility webClient;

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

			List<TerminalDTO> terminalDetailList = new ArrayList<>();
			ResponseDTO responseDTO = null;
			if ((fetchDto.getTerminalId() != null && !fetchDto.getStoreId().isEmpty())) {
				responseDTO = terminalRepository.findAllByParentOrganizationIdAndTerminalId(customerId,
						fetchDto.getTerminalId(), pageable);
				log.info("response from core: terminal-details -> {} : ", responseDTO);
				terminalDetailList = webClient.getInstances(responseDTO, TerminalDTO.class);
				log.info("terminalDetailList size is : {}, terminalDetailList found is: {}", terminalDetailList.size(),
						terminalDetailList);
				terminalDetailList = filterPageableTerminalListForStoreId(fetchDto.getStoreId(), terminalDetailList,
						pageable, responseDTO);
				log.info("filtered terniamlList is: {}", terminalDetailList);
			} else if (fetchDto.getTerminalId() != null) {
				responseDTO = terminalRepository.findAllByParentOrganizationIdAndTerminalId(customerId,
						fetchDto.getTerminalId(), pageable);
				log.info("response from core: terminal-details -> {} : ", responseDTO);
				terminalDetailList = webClient.getInstances(responseDTO, TerminalDTO.class);
				log.info("terminalDetailList size is : {}, terminalDetailList found is: {}", terminalDetailList.size(),
						terminalDetailList);
			} else if (CollectionUtils.isNotEmpty(fetchDto.getStoreId())) {
				responseDTO = terminalRepository.findAllByParentOrganizationIdNonPageable(customerId, pageable);
				log.info("response from core: terminal-details -> {} : ", responseDTO);
				terminalDetailList = webClient.getInstances(responseDTO, TerminalDTO.class);
				log.info("terminalDetailList size is : {}, terminalDetailList found is: {}", terminalDetailList.size(),
						terminalDetailList);
				Comparator<TerminalDTO> comparator = Comparator
						.comparing(TerminalDTO::getLastUpdatedDate, Comparator.nullsLast(Comparator.naturalOrder()))
						.reversed();
				Collections.sort(terminalDetailList, comparator);
				terminalDetailList = filterPageableTerminalListForStoreId(fetchDto.getStoreId(), terminalDetailList,
						pageable, responseDTO);
				log.info("pageable filtered terniamlList is: {}", terminalDetailList);
			} else if (CollectionUtils.isEmpty(fetchDto.getStoreId())
					&& StringUtils.isBlank(fetchDto.getOrganizationId()) && fetchDto.getTerminalId() == null) {
				responseDTO = terminalRepository.findNonDeletedTerminals(pageable);
				log.info("response from core: terminal-details -> {} : ", responseDTO);
				terminalDetailList = webClient.getInstances(responseDTO, TerminalDTO.class);
				log.info("terminalDetailList size is : {}, terminalDetailList found is: {}", terminalDetailList.size(),
						terminalDetailList);
			} else {
				responseDTO = terminalRepository.findAllByParentOrganizationId(customerId, pageable);
				log.info("response from core: terminal-details -> {} : ", responseDTO);
				terminalDetailList = webClient.getInstances(responseDTO, TerminalDTO.class);
				log.info("terminalDetailList size is : {}, terminalDetailList found is: {}", terminalDetailList.size(),
						terminalDetailList);
				Comparator<TerminalDTO> comparator = Comparator
						.comparing(TerminalDTO::getLastUpdatedDate, Comparator.nullsLast(Comparator.naturalOrder()))
						.reversed();
				Collections.sort(terminalDetailList, comparator);
			}
		    
			orgMasterDataObject.setTerminal(terminalDetailList);
			orgMasterDataObject.setPageData(responseDTO != null ? responseDTO.getPageData() : null);
			log.info("Response found is :{}", orgMasterDataObject);
		} catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getMessage());
		}
	}
	
	private List<TerminalDTO> filterPageableTerminalListForStoreId(List<String> storeId,
			List<TerminalDTO> terminalDetailList, Pageable pageable, ResponseDTO responseDTO) {
		List<TerminalDTO> filteredList = new ArrayList<>();
		for (TerminalDTO terminal : terminalDetailList) {
			if (storeId.contains(terminal.getStoreId().toString())) {
				filteredList.add(terminal);
			}
		}

		int start = (int) pageable.getOffset();
		int end = Math.min((start + pageable.getPageSize()), filteredList.size());
		List<TerminalDTO> subList = filteredList.subList(start, end);

		log.info("filteredList size in filterTerminalListForStoreId: {}", filteredList.size());

		Page<TerminalDTO> pageableFilteredTerminalList = new PageImpl<>(subList, pageable, filteredList.size());
		Map<String, Object> pageData = new HashMap<>();
		pageData.put(ApplicationConstants.TOTAL_ELEMENTS, pageableFilteredTerminalList.getTotalElements());
		pageData.put(ApplicationConstants.TOTAL_PAGES, pageableFilteredTerminalList.getTotalPages());
		pageData.put(ApplicationConstants.PAGE_DATA, pageableFilteredTerminalList.getPageable());

		responseDTO.setPageData(pageData);
		return pageableFilteredTerminalList.getContent();
	}

}
