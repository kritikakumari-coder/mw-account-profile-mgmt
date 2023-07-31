package com.finnomo.mw.repo;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchDto;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author biswa.sahoo
 *
 */
@Slf4j
@Component
public class CustomerKycRepository {
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Autowired
	private WebClientUtility webClient;

	private static final String CREATION_DATE_TIME = "creationDateTime";
	private static final String IS_DELETED = "isDeleted";
	public static final String KYC_TICKET_ID = "kycTicketId";
	public static final String TICKET_TYPE = "ticketType";
	public static final String IS_ENABLED = "isEnabled";
	public static final String KYC_STATUS = "kycStatus";
	public static final String RESIDENT_ID = "residentId";
	public static final String RID_EXPIRY_DATE = "ridExpiryDate";

	public CustomerKyc findFirstByCustomerIdOrderByCreationDateTimeDesc(Long customerId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_KYC, criterias,
				Utility.getSortParam(CREATION_DATE_TIME, Direction.DESC));

		return webClient.getFirstInstance(responseDto, CustomerKyc.class);

	}
	
//	ignore isDeleted  
	public CustomerKyc findByCustomerIdOrderByCreationDateTimeDesc(Long customerId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_KYC, criterias,
				Utility.getSortParam(CREATION_DATE_TIME, Direction.DESC));

		return webClient.getFirstInstance(responseDto, CustomerKyc.class);

	}

	public CustomerKyc findFirstByCustomerIdAndKycStatusOrderByCreationDateTimeDesc(Long customerId,
			KycStatus kycStatus) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL),
				new SearchCriteria(KYC_STATUS, kycStatus, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_KYC, criterias,
				Utility.getSortParam(CREATION_DATE_TIME, Direction.DESC));

		return webClient.getFirstInstance(responseDto, CustomerKyc.class);

	}

	public CustomerKyc findFirstByCustomerIdAndIsEnabledOrderByCreationDateTimeDesc(Long customerId,
			boolean isEnabled) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_ENABLED, isEnabled, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_KYC, criterias,
				Utility.getSortParam(CREATION_DATE_TIME, Direction.DESC));

		return webClient.getFirstInstance(responseDto, CustomerKyc.class);

	}

	public List<CustomerKyc> findAllByCustomerIdOrderByCreationDateTimeDesc(Long customerId) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_KYC, criterias, Utility.getSortParam(CREATION_DATE_TIME, Direction.DESC));

		return webClient.getInstances(responseDto, CustomerKyc.class);
	}

	public List<CustomerKyc> findAllByUserType(UserType userType) {
		List<SearchCriteria> criterias = Arrays.asList(
				new SearchCriteria(ApplicationConstants.USER_TYPE, userType, SearchOperation.EQUAL),
				new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_KYC, criterias, null);

		return webClient.getInstances(responseDto, CustomerKyc.class);

	}

	public List<CustomerKyc> findAll() {
		List<SearchCriteria> criterias = Arrays.asList(new SearchCriteria(IS_DELETED, false, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_KYC, criterias, null);

		return webClient.getInstances(responseDto, CustomerKyc.class);
	}

	public ResponseDTO update(Map<String, Object> map, CustomerKyc customerKyc) {

		if (map.isEmpty()) {
			log.info("No Customer Kyc Update");
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
		return webClient.updateCore(CoreAPIConstants.CUSTOMER_KYC + customerKyc.getKycDetailsId(), map);

	}

	public CustomerKyc update(CustomerKyc customerKyc, Map<String, Object> kycUpdates) {
		if (kycUpdates == null || kycUpdates.isEmpty()) {
			log.info("No Kyc Updates");
			return customerKyc;
		}
		return webClient.updateCore(CoreAPIConstants.CUSTOMER_KYC + customerKyc.getKycDetailsId(), kycUpdates,
				CustomerKyc.class);
	}

	public ResponseDTO findAllByUserTypeAndTicketIdOrMobileOrName(String customerId, SearchDto searchDto, Pageable pageable) {

		List<SearchCriteria> criterias ;
		if(searchDto.getTicketIdOrMobileOrName() != null) {
			criterias = Arrays
					.asList(
							new SearchCriteria(true,ApplicationConstants.KYC_TICKET_ID, searchDto.getTicketIdOrMobileOrName(), SearchOperation.EQUAL),
							new SearchCriteria(true,ApplicationConstants.MOBILE, searchDto.getTicketIdOrMobileOrName(), SearchOperation.EQUAL),
							new SearchCriteria(true,ApplicationConstants.FIRST_NAME, searchDto.getTicketIdOrMobileOrName(), SearchOperation.MATCH_IGNORE_CASE),
							new SearchCriteria(false,ApplicationConstants.USER_TYPE, searchDto.getUserType(), SearchOperation.EQUAL),
							new SearchCriteria(false,ApplicationConstants.IS_DELETED,1, SearchOperation.NOT_EQUAL),
							new SearchCriteria(false,ApplicationConstants.IS_ENABLED,0, SearchOperation.NOT_EQUAL),
							new SearchCriteria(false,ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
							!StringUtils.isEmpty(searchDto.getKycStatus())?
									new SearchCriteria(false,ApplicationConstants.KYC_STATUS, searchDto.getKycStatus(), SearchOperation.EQUAL):
										new SearchCriteria(false,ApplicationConstants.KYC_STATUS, null, SearchOperation.NOT_NULL));
		}else {
			criterias = Arrays
					.asList(new SearchCriteria(ApplicationConstants.USER_TYPE, searchDto.getUserType(), SearchOperation.EQUAL),
							new SearchCriteria(ApplicationConstants.IS_ENABLED,0, SearchOperation.NOT_EQUAL),
							new SearchCriteria(ApplicationConstants.IS_DELETED,1, SearchOperation.NOT_EQUAL),
							new SearchCriteria(ApplicationConstants.KYC_TICKET_ID, null, SearchOperation.NOT_NULL),
							new SearchCriteria(false,ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
							!StringUtils.isEmpty(searchDto.getKycStatus())?
									new SearchCriteria(false,ApplicationConstants.KYC_STATUS, searchDto.getKycStatus(), SearchOperation.EQUAL):
										new SearchCriteria(false,ApplicationConstants.KYC_STATUS, null, SearchOperation.NOT_NULL));
		}
		
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_KYC, criterias,
				Utility.getPageableParams(pageable));
	}

	public ResponseDTO findAllByUserTypeAndTicketIdNotNullAndCreationDateTimeBetween(String customerId, SearchDto searchDto
			,Timestamp startDateTime, Timestamp endDateTime, Pageable pageable) {
		List<SearchCriteria> criterias;		
		if(searchDto.getTicketIdOrMobileOrName() != null) {
			criterias = new ArrayList<>(Arrays.asList(
					new SearchCriteria(false,ApplicationConstants.KYC_TICKET_ID, searchDto.getTicketIdOrMobileOrName(), SearchOperation.EQUAL),
					new SearchCriteria(true,ApplicationConstants.MOBILE, searchDto.getTicketIdOrMobileOrName(), SearchOperation.EQUAL),
					new SearchCriteria(true,ApplicationConstants.FIRST_NAME, searchDto.getTicketIdOrMobileOrName(), SearchOperation.MATCH_IGNORE_CASE),
					new SearchCriteria(ApplicationConstants.USER_TYPE, searchDto.getUserType(), SearchOperation.EQUAL),
					new SearchCriteria(CREATION_DATE_TIME, startDateTime, SearchOperation.GREATER_THAN_EQUAL),
					new SearchCriteria(CREATION_DATE_TIME, endDateTime, SearchOperation.LESS_THAN_EQUAL),
					new SearchCriteria(false,ApplicationConstants.IS_DELETED,1, SearchOperation.NOT_EQUAL),
					new SearchCriteria(false,ApplicationConstants.IS_ENABLED,0, SearchOperation.NOT_EQUAL),
					new SearchCriteria(false,ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
					!StringUtils.isEmpty(searchDto.getKycStatus())?
							new SearchCriteria(false,ApplicationConstants.KYC_STATUS, searchDto.getKycStatus(), SearchOperation.EQUAL):
								new SearchCriteria(false,ApplicationConstants.KYC_STATUS, null, SearchOperation.NOT_NULL)));
		} else if(searchDto.getTicketIdOrMobileOrName() != null && !searchDto.getTicketIdOrMobileOrName().equalsIgnoreCase("ALL")) {
			criterias = new ArrayList<>(Arrays.asList(
					new SearchCriteria(TICKET_TYPE, searchDto.getTicketType(), SearchOperation.EQUAL),
					new SearchCriteria(ApplicationConstants.USER_TYPE, searchDto.getUserType(), SearchOperation.EQUAL),
					new SearchCriteria(CREATION_DATE_TIME, startDateTime, SearchOperation.GREATER_THAN_EQUAL),
					new SearchCriteria(CREATION_DATE_TIME, endDateTime, SearchOperation.LESS_THAN_EQUAL),
					new SearchCriteria(false,ApplicationConstants.IS_DELETED,1, SearchOperation.NOT_EQUAL),
					new SearchCriteria(false,ApplicationConstants.IS_ENABLED,0, SearchOperation.NOT_EQUAL),
					new SearchCriteria(ApplicationConstants.KYC_TICKET_ID, null, SearchOperation.NOT_NULL),
					new SearchCriteria(false,ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
					!StringUtils.isEmpty(searchDto.getKycStatus())?
							new SearchCriteria(false,ApplicationConstants.KYC_STATUS, searchDto.getKycStatus(), SearchOperation.EQUAL):
								new SearchCriteria(false,ApplicationConstants.KYC_STATUS, null, SearchOperation.NOT_NULL)
					));
		} else {
			criterias = new ArrayList<>(Arrays.asList(
					new SearchCriteria(ApplicationConstants.USER_TYPE, searchDto.getUserType(), SearchOperation.EQUAL),
					new SearchCriteria(CREATION_DATE_TIME, startDateTime, SearchOperation.GREATER_THAN_EQUAL),
					new SearchCriteria(CREATION_DATE_TIME, endDateTime, SearchOperation.LESS_THAN_EQUAL),
					new SearchCriteria(false,ApplicationConstants.IS_DELETED,1, SearchOperation.NOT_EQUAL),
					new SearchCriteria(false,ApplicationConstants.IS_ENABLED,0, SearchOperation.NOT_EQUAL),
					new SearchCriteria(ApplicationConstants.KYC_TICKET_ID, null, SearchOperation.NOT_NULL),
					new SearchCriteria(false,ApplicationConstants.CUSTOMER_ID, customerId, SearchOperation.EQUAL),
					!StringUtils.isEmpty(searchDto.getKycStatus())?
						new SearchCriteria(false,ApplicationConstants.KYC_STATUS, searchDto.getKycStatus(), SearchOperation.EQUAL):
							new SearchCriteria(false,ApplicationConstants.KYC_STATUS, null, SearchOperation.NOT_NULL)
					));
		}
		//add criteria for ticket type
		if(!StringUtils.isEmpty(searchDto.getTicketType()) && !searchDto.getTicketType().equalsIgnoreCase("ALL"))
			criterias.add(new SearchCriteria(TICKET_TYPE, searchDto.getTicketType(), SearchOperation.EQUAL));
		return webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_KYC, criterias,
				Utility.getPageableParams(pageable));
	}
	
}