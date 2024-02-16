package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TemporaryImagesDTO;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TemporaryImagesRepository {
	
	private String CUSTOMER_ID = "customerId";
	private String TICKET_ID = "referenceId";
	private String TEMPORARY_IMAGES = "/temporary-images";
	private String SLASH = "/";
	
	@Autowired
	WebClientUtility webClient;

	public List<TemporaryImagesDTO> findAllByUserIdAndReferenceId(String organisationCode, String ticketId) {
		List<SearchCriteria> searchCriteria = Arrays.asList(new SearchCriteria(CUSTOMER_ID, organisationCode, SearchOperation.EQUAL),
				new SearchCriteria(TICKET_ID, ticketId, SearchOperation.EQUAL));
		
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(TEMPORARY_IMAGES + SLASH, searchCriteria, null);
		log.info("response from core found is : {}", responseDto);
		return webClient.getInstances(responseDto, TemporaryImagesDTO.class);
	}

}
