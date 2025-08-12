package com.finnomo.mw.repo;

import static com.finnomo.mw.constants.APIConstants.CUSTOMER;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CustomerProfileRepository {

	@Value("${core.profile.url}")
	private String profileURI;
	@Autowired
	private WebClientUtility webClient;
	@Autowired
	WebClient.Builder webClientBuilder;

	public static final String APP_LANGUAGE = "appLanguage";
	public static final String IS_NOTIFICATION_ENABLED = "isNotificationEnabled";
	public static final String SOURCE_OF_FUNDS = "sourceOfFunds";
	public static final String IS_TXN_EMAIL_NOTIFICATION_ENABLED = "isTxnEmailNotificationEnabled";
	public static final String REFERENCE_ID = "referenceId";
	public static final String CREATER_MERCHANT_CODE = "creatorMerchantCode";
	public static final String USER_TYPE = "userType";
	public static final String EMAIL = "email";
	public static final String RESIDENT_ID = "residentId";
	public static final String MOBILE = "mobile";
	public static final String USER_SUB_TYPE = "userSubType";
	public static final String CR_NO = "commercialRegistrationNumber";
	public static final String IS_DELETED = "isDeleted";
	public static final String FIRST_NAME = "firstName";
	public static final String MIDDLE_NAME = "middelName";
	public static final String LAST_NAME = "lastName";
	public static final String NATIONALITY = "customerNationality";
	public static final String KIN_ID = "kinId";
	public static final String PARENT_CUSTOMER_ID = "parentCustomerId";
	public static final String PASSCODE_CHANGE_COUNTER = "passcodeChangeCounter";
	public static final String DEVICE_CHANGE_COUNTER = "deviceChangeCounter";
	public static final String FORGOT_PASSCODE_COUNTER = "forgotPasscodeCounter";
	public static final String INVALID_LOGIN_COUNTER = "invalidLoginCounter";
	public static final String ONLINE_VERIFICATION_COUNTER = "onlineVerificationCounter";
	public static final String KYC_UPDATE_COUNTER = "kycUpdateCounter";
	public static final String RESIDENT_ID_TYPE = "residentIdType";
	public static final String PASSPORT_EXPIRY_DATE = "passPortExpiryDate";
	public static final String QATAR_VISA_NUMBER = "qatarVisaNumber";
	public static final String QCB_STATUS = "qcbStatus";
	public static final String QCB_CHECK_DATE_TIME = "qcbCheckDateTime";
	public static final String QCB_ACC_REG_ID = "qcbAccountRegistrationId";
	public static final String ACCOUNT_TYPE = "accountType";
	public static final String EMAIL_VERIFICATION_DATE = "emailVerificationDate";
	public static final String IS_EMAIL_VERIFIED = "isEmailVerified";
	public static final String IS_ENABLED = "isEnabled";
	public static final String SERVICE_NUMBER = "serviceNumber";
	public static final String STORE_TYPE = "storeType";
	public static final String LATITUDE = "latitude";
	public static final String LONGITUDE = "longitude";
	public static final String CREATED_BY = "createdBy";
	private static final String CREATED_DATE_TIME = "createdTimestamp";
	private static final String IS_ACTIVE = "isActive";
	private static final String CUSTOMER_ID = "customerId";

	public CustomerProfile findFirstByReferenceIdAndUserType(String referenceId, UserType userType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(REFERENCE_ID, referenceId, SearchOperation.EQUAL),
				new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);

	}

	public CustomerProfile findFirstByReferenceId(String referenceId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(REFERENCE_ID, referenceId, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);

	}

	public CustomerProfile findFirstByMobileAndUserTypeAndUserSubType(String mobile, UserType userType,
			UserSubType userSubType) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(MOBILE, mobile, SearchOperation.EQUAL),
				new SearchCriteria(false, USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(false, USER_SUB_TYPE, userSubType, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);
	}

	public CustomerProfile findByCustomerId(Long customerId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);
	}

	public List<CustomerProfile> findAllByUserTypeAndMobile(UserType userType, String mobile) {

		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(MOBILE, mobile, SearchOperation.MATCH));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getSortParam(CREATED_DATE_TIME, Direction.DESC));

		return webClient.getInstances(responseDto, CustomerProfile.class);
	}

	public List<CustomerProfile> findAllByUserTypeAndEmail(UserType userType, String email) {

		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(EMAIL, email, SearchOperation.EQUAL_IGNORE_CASE));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerProfile.class);
	}

	public List<CustomerProfile> findAllByUserTypeAndCustomerIds(UserType userType, List<Long> customerIds) {

		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerIds, SearchOperation.IN));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerProfile.class);
	}

	public ResponseDTO findAllByUserTypeAndUserSubTypeIn(UserType userType, List<UserSubType> userSubTypes,
			Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(USER_SUB_TYPE, userSubTypes, SearchOperation.IN));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));

	}

	public CustomerProfile update(Map<String, Object> map, CustomerProfile profile) {

		if (map.isEmpty()) {
			log.info("No Profile Update");
			return profile;
		}
		return webClient.updateCore(CoreAPIConstants.CUSTOMER_PROFILE + profile.getCustomerProfileId(), map,
				CustomerProfile.class);

	}

	public CustomerProfile findByMobile(String mobile) {

		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(MOBILE, mobile, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);
	}

	public CustomerProfile findFirstByCustomerIdAndUserType(String customerId, UserType userType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(REFERENCE_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);
	}

	public CustomerProfile findByCustomerIdAndUserType(Long customerId, UserType userType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);
	}

	public CustomerProfile save(CustomerProfile customerProfile) {
		return webClient.saveCore(CoreAPIConstants.CUSTOMER_PROFILE, customerProfile, CustomerProfile.class);
	}

	public ResponseDTO findAllByUserTypeAndResidentIdType(UserType userType, ResidentIdType idType, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(RESIDENT_ID_TYPE, idType, SearchOperation.EQUAL));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));

	}

	public ResponseDTO findAllByUserTypeAndResidentIdTypeAndResidentIdNumber(UserType userType, ResidentIdType idType,
			String idNumber, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(RESIDENT_ID_TYPE, idType, SearchOperation.EQUAL),
				new SearchCriteria(RESIDENT_ID, idNumber, SearchOperation.EQUAL));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));
	}

	public ResponseDTO findAllByUserTypeAndFirstName(UserType userType, String name, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(FIRST_NAME, name, SearchOperation.MATCH_IGNORE_CASE));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));
	}

	public List<CustomerProfile> findAllByParentCustomerIdAndUserType(Long customerId, UserType userType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.PARENT_CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerProfile.class);
	}

	public CustomerProfile findByCustomerIdAndUserTypeAndUserSubType(Long customerId, UserType userType,
			UserSubType userSubType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(USER_SUB_TYPE, userSubType, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);
	}

	public ResponseDTO findAllByParentCustomerIdAndUserType(Long customerId, UserType userType, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.PARENT_CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));

	}

	public List<CustomerProfile> findAllByParentCustomerId(Long customerId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.PARENT_CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerProfile.class);
	}

	public CustomerProfile findByCustomerId(String customerId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);
	}

	public ResponseDTO findAllStoresBySearchText(String searchText, Pageable pageable) {
		List<SearchCriteria> criterias = new ArrayList<>();
		criterias.add(new SearchCriteria(true, MOBILE, searchText, SearchOperation.MATCH_IGNORE_CASE));
		criterias.add(new SearchCriteria(true, FIRST_NAME, searchText, SearchOperation.MATCH_IGNORE_CASE));
		criterias.add(new SearchCriteria(true, EMAIL, searchText, SearchOperation.MATCH_IGNORE_CASE));
		criterias.add(new SearchCriteria(USER_TYPE, UserType.STORE, SearchOperation.MATCH_IGNORE_CASE));
		criterias.add(new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));
		if (StringUtils.isNumeric(searchText))
			criterias
					.add(new SearchCriteria(true, ApplicationConstants.CUSTOMER_ID, searchText, SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));

	}

	public ResponseDTO findAllStoresBySearchTextAndOrgId(String searchText, String orgId, Pageable pageable) {
		List<SearchCriteria> criterias = new ArrayList<>();
		criterias.add(new SearchCriteria(true, MOBILE, searchText, SearchOperation.MATCH_IGNORE_CASE));
		criterias.add(new SearchCriteria(true, FIRST_NAME, searchText, SearchOperation.MATCH_IGNORE_CASE));
		criterias.add(new SearchCriteria(true, EMAIL, searchText, SearchOperation.MATCH_IGNORE_CASE));
		criterias.add(new SearchCriteria(PARENT_CUSTOMER_ID, orgId, SearchOperation.EQUAL));
		criterias.add(new SearchCriteria(USER_TYPE, UserType.STORE, SearchOperation.MATCH_IGNORE_CASE));
		criterias.add(new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		if (StringUtils.isNumeric(searchText))
			criterias
					.add(new SearchCriteria(true, ApplicationConstants.CUSTOMER_ID, searchText, SearchOperation.EQUAL));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));

	}

	public ResponseDTO findAllByUserType(UserType userType, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));

	}

	public ResponseDTO findAllByUserSubTypeAndFirstName(List<UserSubType> userSubTypes, String name,
			Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(USER_SUB_TYPE, userSubTypes, SearchOperation.IN),
				new SearchCriteria(FIRST_NAME, name, SearchOperation.MATCH_IGNORE_CASE));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));
	}

	public CustomerProfile findAllByUserSubTypeAndEmail(UserSubType userSubType, String email) {

		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(USER_SUB_TYPE, userSubType, SearchOperation.EQUAL),
				new SearchCriteria(EMAIL, email, SearchOperation.EQUAL_IGNORE_CASE),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerProfile.class);
	}

	public List<CustomerProfile> findAllByMobileAndIsEnabled(String username, boolean isEnabled) {

		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(MOBILE, username, SearchOperation.MATCH),
				new SearchCriteria(IS_ENABLED, isEnabled, SearchOperation.EQUAL));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerProfile.class);

	}

	public List<CustomerProfile> findAllByFirstNameIgnoreCaseAndIsEnabled(String username, boolean isEnabled) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(FIRST_NAME, username, SearchOperation.EQUAL),
				new SearchCriteria(IS_ENABLED, isEnabled, SearchOperation.EQUAL));
		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerProfile.class);
	}

	public List<CustomerProfile> findAllByUserTypeAndMobileAndUserSubTypeNotIn(UserType userType, String mobile,
			UserSubType excludeUserSubType) {

		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(MOBILE, mobile, SearchOperation.MATCH),
				new SearchCriteria(USER_SUB_TYPE, excludeUserSubType, SearchOperation.NOT_EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getSortParam(CREATED_DATE_TIME, Direction.DESC));

		return webClient.getInstances(responseDto, CustomerProfile.class);
	}

	public List<CustomerProfile> findAllByUserTypeAndEmailAndUserSubTypeNotIn(UserType userType, String email,
			UserSubType excludeUserSubType) {

		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(EMAIL, email, SearchOperation.EQUAL_IGNORE_CASE),
				new SearchCriteria(USER_SUB_TYPE, excludeUserSubType, SearchOperation.NOT_EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerProfile.class);
	}

	public List<CustomerProfile> findAllByUserTypeAndCustomerIdsAndUserSubTypeNotIn(UserType userType,
			List<Long> customerIds, UserSubType excludeUserSubType) {

		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerIds, SearchOperation.IN),
				new SearchCriteria(USER_SUB_TYPE, excludeUserSubType, SearchOperation.NOT_EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				null);

		return webClient.getInstances(responseDto, CustomerProfile.class);
	}

	public ResponseDTO findAllByUserTypeAndFirstNameAndUserSubTypeNotIn(UserType userType, String name,
			UserSubType excludeUserSubType, Pageable pageable) {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(FIRST_NAME, name, SearchOperation.MATCH_IGNORE_CASE),
				new SearchCriteria(USER_SUB_TYPE, excludeUserSubType, SearchOperation.NOT_EQUAL));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));
	}

	public ResponseDTO findFirstByAgentIdAndSearchText(Long agentId, String searchText, Pageable pageable) {
		List<SearchCriteria> criterias = new ArrayList<>();
		if(StringUtils.isNotBlank(searchText)) {
			
			criterias.add(new SearchCriteria(true, FIRST_NAME, searchText, SearchOperation.MATCH_IGNORE_CASE));
			criterias.add(new SearchCriteria(true, MIDDLE_NAME, searchText, SearchOperation.MATCH_IGNORE_CASE));
			criterias.add(new SearchCriteria(true, LAST_NAME, searchText, SearchOperation.MATCH_IGNORE_CASE));

			if(StringUtils.isNumeric(searchText)) {
				criterias.add(new SearchCriteria(true, MOBILE, searchText, SearchOperation.MATCH_IGNORE_CASE));
			}
		}

		criterias.add(new SearchCriteria(USER_TYPE, UserType.CUSTOMER, SearchOperation.EQUAL));
		criterias.add(new SearchCriteria(CREATED_BY, agentId, SearchOperation.EQUAL));
		ResponseDTO response =  webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));
		return response;
	}
	
	public ResponseDTO findAllByParentCustomerIdAndUserTypeAndIsActive(Long customerId, UserType userType, Pageable pageable, boolean isStoreActive) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.PARENT_CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(IS_ACTIVE, isStoreActive, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));

	}

	public ResponseDTO findAllByUserTypeAndCustomerIdsOrName(UserType userType, List<Long> orgIds, String name,
			Pageable pageable) {
				List<SearchCriteria> criterias = new ArrayList<>();
				criterias.add(new SearchCriteria(true, FIRST_NAME, name, SearchOperation.MATCH_IGNORE_CASE));
				criterias.add(new SearchCriteria(true, CUSTOMER_ID , orgIds, SearchOperation.IN));
				criterias.add(new SearchCriteria(USER_TYPE, userType, SearchOperation.EQUAL));

				return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_PROFILE, criterias,
				Utility.getPageableParams(pageable));
				
	}

}
