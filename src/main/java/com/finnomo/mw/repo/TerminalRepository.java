package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TerminalDTO;
import com.finnomo.mw.model.TerminalDetails;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TerminalRepository {
	
	public static final String TERMINAL_ID = "terminalId";
	public static final String PARENT_ORGANIZATION_ID = "parentOrganizationId";
	public static final String ORGANIZATION_ID = "organizationId";


	@Autowired
	private WebClientUtility webClient;
	
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	
	public TerminalDetails findByTerminalId(Long terminalId) {

		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(TERMINAL_ID, terminalId, SearchOperation.EQUAL),
						new SearchCriteria(ApplicationConstants.IS_DELETED, Boolean.FALSE, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.TERMINAL_DETAILS, criterias,
				null);

		return webClient.getFirstInstance(responseDTO, TerminalDetails.class);
	}

	
	public ResponseDTO update(Map<String, Object> map, Long terminalId) {

		if (map.isEmpty()) {
			log.info("No Terminal Update");
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		return webClient.updateCore(CoreAPIConstants.TERMINAL_DETAILS + terminalId, map);

	}
	
	public ResponseDTO findAllByParentOrganizationId(Long parentOorganizationId,Pageable pageable) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(PARENT_ORGANIZATION_ID, parentOorganizationId, SearchOperation.EQUAL),
						new SearchCriteria(ApplicationConstants.IS_DELETED, Boolean.FALSE, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.TERMINAL_DETAILS, criterias,
				Utility.getPageableParams(pageable));
		}
	
	public ResponseDTO findAllByParentOrganizationIdAndTerminalId(Long parentOorganizationId, Long termianlId,Pageable pageable) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(PARENT_ORGANIZATION_ID, parentOorganizationId, SearchOperation.EQUAL),
						new SearchCriteria(TERMINAL_ID, termianlId, SearchOperation.EQUAL),
						new SearchCriteria(ApplicationConstants.IS_DELETED, Boolean.FALSE, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.TERMINAL_DETAILS, criterias,
				Utility.getPageableParams(pageable));
	}


	public ResponseDTO findNonDeletedTerminals(Pageable pageable) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.IS_DELETED, Boolean.FALSE, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.TERMINAL_DETAILS, criterias,
				Utility.getPageableParams(pageable));
	}
	
	public ResponseDTO findAllByParentOrganizationIdNonPageable(Long parentOorganizationId,Pageable pageable) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(PARENT_ORGANIZATION_ID, parentOorganizationId, SearchOperation.EQUAL),
						new SearchCriteria(ApplicationConstants.IS_DELETED, Boolean.FALSE, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.TERMINAL_DETAILS, criterias,
				null);
		}
	
}
