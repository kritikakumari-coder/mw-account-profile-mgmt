package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TerminalDTO;
import com.finnomo.mw.model.TerminalDetails;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TerminalRepository {
	
	public static final String TERMINAL_ID = "terminalId";
	public static final String PARENT_ORGANIZATION_ID = "parentOrganizationId";
	public static final String STORE_ID = "storeId";
	public static final String ORGANIZATION_ID = "organizationId";


	@Autowired
	private WebClientUtility webClient;
	
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;
	
	public TerminalDetails findByTerminalId(Long terminalId) {

		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(TERMINAL_ID, terminalId, SearchOperation.EQUAL));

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
	
	public List<TerminalDTO> findAllByParentOrganizationId(Long parentOorganizationId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(PARENT_ORGANIZATION_ID, parentOorganizationId, SearchOperation.EQUAL));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.TERMINAL_DETAILS, criterias,
				null);
		return webClient.getInstances(responseDTO, TerminalDTO.class);
	}
	
	public List<TerminalDTO> findAllByParentOrganizationIdAndTerminalId(Long parentOorganizationId, Long termianlId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(PARENT_ORGANIZATION_ID, parentOorganizationId, SearchOperation.EQUAL),
						new SearchCriteria(TERMINAL_ID, termianlId, SearchOperation.EQUAL));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.TERMINAL_DETAILS, criterias,
				null);
		return webClient.getInstances(responseDTO, TerminalDTO.class);
	}


	public List<TerminalDTO> findAllByParentOrganizationIdAndStoreId(Long parentOorganizationId, List<String> storeId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(PARENT_ORGANIZATION_ID, parentOorganizationId, SearchOperation.EQUAL),
						new SearchCriteria(STORE_ID, storeId, SearchOperation.IN));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.TERMINAL_DETAILS, criterias,
				null);

		return webClient.getInstances(responseDTO, TerminalDTO.class);
	}

	public List<TerminalDTO> findAllByTerminalIdAndStoreIdAndParentOrganizationId(Long terminalId, List<String> storeId,
			Long parentOrganizationId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(TERMINAL_ID, terminalId, SearchOperation.EQUAL),						
						new SearchCriteria(STORE_ID, storeId, SearchOperation.IN),
						new SearchCriteria(PARENT_ORGANIZATION_ID, parentOrganizationId, SearchOperation.EQUAL));
		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.TERMINAL_DETAILS, criterias,
				null);

		return webClient.getInstances(responseDTO, TerminalDTO.class);
	}



}
