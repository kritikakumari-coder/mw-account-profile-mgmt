package com.finnomo.mw.repo;

import static com.finnomo.mw.util.SearchCriteria.SearchOperation.EQUAL;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UserDetailDTO;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class UserDetailRepository {
	
	public static final String IS_DELETED = "isDeleted";
	private static final String CUSTOMER_ID = "customerId";
	private static final String CREATED_ON = "createdOn";

	@Value("${core.profile.url}")
	private String profileURI;

	@Autowired
	WebClient.Builder webClientBuilder;
	@Autowired
	private WebClientUtility webClient;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	
	public UserDetail findFirstByCustomerIdAndMobileOrCustomerIdAndEmail(Long customerId, String username,
			String uName) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(true, ApplicationConstants.USERNAME, username, SearchOperation.MATCH),
				new SearchCriteria(true, ApplicationConstants.USERNAME, uName, SearchOperation.MATCH),
		new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL));


		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.USER_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, UserDetail.class);

	}

	public UserDetail findFirstByCustomerId(Long customerId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.USER_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, UserDetail.class);

	}

	public UserDetail findByCustomerIdAndEmailIgnoreCase(Long customerId, String email) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(false, "email", email, SearchOperation.MATCH));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.USER_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDto, UserDetail.class);
	}

	public UserDetailDTO findFirstByEmailIgnoreCaseOrMobileAndUserTypeAndUserSubType(String email,
			String updateMobileNo, UserType userType, UserSubType userSubType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.EMAIL, email, SearchOperation.EQUAL_IGNORE_CASE),
				new SearchCriteria(true, ApplicationConstants.MOBILE, updateMobileNo, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.USER_SUB_TYPE, userSubType, SearchOperation.EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.USER_DETAIL, criterias, null);

		return webClient.getFirstInstance(responseDTO, UserDetailDTO.class);
	}

	public ResponseDTO update(Map<String, Object> map, UserDetail userDetailData) {

		if (map.isEmpty()) {
			log.info("No Profile Update");
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		return webClient.updateCore(CoreAPIConstants.USER_DETAIL + userDetailData.getUserDetailId(), map);

	}

	public ResponseDTO save(UserDetail userDetails) {

		return webClientBuilder.build().patch()
				.uri(profileURI.concat(CoreAPIConstants.USER_DETAIL)
						.concat(ApplicationConstants.Delimiters.FORWARD_SLASH)
						.concat(userDetails.getUserDetailId().toString()))
				.bodyValue(userDetails).retrieve().bodyToMono(ResponseDTO.class).block();
	}
	
	public List<UserDetail> findByCustomerId(Long customerId){
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(CUSTOMER_ID, customerId, EQUAL),
				new SearchCriteria(IS_DELETED, false, EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.USER_DETAIL, criterias, null);

		return webClient.getInstances(responseDTO, UserDetail.class);
	}
	
	public UserDetail saveCore(UserDetail userDetail) {
		return webClient.saveCore(CoreAPIConstants.USER_DETAIL, userDetail, UserDetail.class);
	}
	
	public List<UserDetail> findAllByCustomerIdOrderByCreatedOn(Long customerId){
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(CUSTOMER_ID, customerId, EQUAL),
				new SearchCriteria(IS_DELETED, false, EQUAL));

		ResponseDTO responseDTO = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.USER_DETAIL, criterias, Utility.getSortParam(CREATED_ON,Direction.ASC));

		return webClient.getInstances(responseDTO, UserDetail.class);
	}
	
}
