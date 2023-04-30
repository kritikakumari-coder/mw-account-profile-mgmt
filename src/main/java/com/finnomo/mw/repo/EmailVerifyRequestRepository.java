package com.finnomo.mw.repo;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.EmailVerifyRequestDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sandeep4.chauhan
 *
 */
@Slf4j
@Component
public class EmailVerifyRequestRepository {
	
	
	@Autowired
	private WebClientUtility webClient;
	@Autowired
	WebClient.Builder webClientBuilder;
	
	public static final String CREATED_ON = "createdOn";
	public static final String LINK_EXPIRED_TIME = "linkExpiredTimestamp";
	public static final String LINK_EXPIRED = "isLinkExpired";
	
	public List<EmailVerifyRequestDTO> findAllByCustomerIdAndCreatedOnGreaterThanEqualOrderByCreatedOnDesc(Long customerId,
			Timestamp startDate){
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL)
//				,new SearchCriteria(CREATED_ON, DateUtility.getTimefromTimestamp(startDate, DateUtility.DD_MM_YYYY_HH_MM_SS_AA) , SearchOperation.GREATER_THAN_EQUAL)
				);

		Map<String, Object> queryParams = new HashMap<>();
		queryParams.put(WebClientUtility.SORT, CREATED_ON + "," + WebClientUtility.DESC);
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.EMAIL_VERIFY_REQUEST + CoreAPIConstants.SLASH, criterias,
				queryParams);

		return webClient.getInstances(responseDto, EmailVerifyRequestDTO.class);
	}
	
	public EmailVerifyRequestDTO update(Map<String, Object> map, EmailVerifyRequestDTO previousEmailRequest) {
		if (map.isEmpty()) {
			log.info("No Profile Update");
			return previousEmailRequest;
		}
		return webClient.updateCore(CoreAPIConstants.EMAIL_VERIFY_REQUEST + CoreAPIConstants.SLASH + previousEmailRequest.getEmailVerifyReqId(), map,
				EmailVerifyRequestDTO.class);
	}
	
	public EmailVerifyRequestDTO save(EmailVerifyRequestDTO newEmailRequest) {
		return webClient.saveCore(CoreAPIConstants.EMAIL_VERIFY_REQUEST, newEmailRequest, EmailVerifyRequestDTO.class);
	}
}
