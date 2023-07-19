package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.ModuleStepMaster;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.WebClientUtility;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;

@Component
public class ModuleStepMasterRepository{
	
	@Autowired
	private WebClientUtility webClient;
	@Autowired
	WebClient.Builder webClientBuilder;

	private static final String URI = "uri";
	
	public ModuleStepMaster findFirstByUriIgnoreCase(String uri) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(URI, uri, SearchOperation.MATCH_IGNORE_CASE));

		ResponseDTO responseDTO = webClient.getDataFromCoreCommonWithCriteria(CoreAPIConstants.MODULE_DROPOWN,
				criterias, null);
		return webClient.getFirstInstance(responseDTO, ModuleStepMaster.class);
	}

}
