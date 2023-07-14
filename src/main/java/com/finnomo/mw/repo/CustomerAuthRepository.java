package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CustomerAuthRepository {

	@Value("${core.onboard.url}")
	private String onboardURI;

	@Autowired
	private WebClientUtility webClient;
	@Autowired
	WebClient.Builder webClientBuilder;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	private static final String USER_DETAIL_ID = "userDetailId";
	public static final String PASSWORD = "password";

	public CustomerAuth findByUserDetailId(Long userDetailId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(USER_DETAIL_ID, userDetailId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_AUTH, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerAuth.class);

	}

	public CustomerAuth findByCustomerId(Long customerId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_AUTH, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerAuth.class);
	}

	public ResponseDTO update(Map<String, Object> map, CustomerAuth customerAuth) {

		if (map.isEmpty()) {
			log.info("No Auth Update");
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		return webClient.updateCore(CoreAPIConstants.CUSTOMER_AUTH + customerAuth.getCustomerAuthId(), map);

	}

	public ResponseDTO save(CustomerAuth customerAuth) {

		return webClientBuilder.build().post().uri(onboardURI.concat(CoreAPIConstants.CUSTOMER_AUTH))
				.bodyValue(customerAuth).retrieve().bodyToMono(ResponseDTO.class).block();
	}
	
	public ResponseDTO update(Map<String, Object> map, Long customerId) {

		if (map.isEmpty()) {
			log.info("No Auth Update");
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		return webClient.updateCore(CoreAPIConstants.CUSTOMER_AUTH + customerId, map);

	}

}
