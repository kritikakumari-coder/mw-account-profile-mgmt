package com.finnomo.mw.service;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.CustomerProfilePagingDTO;
import com.finnomo.mw.dto.CustomerSearchWalletResponseDto;
import com.finnomo.mw.dto.OrgCC;
import com.finnomo.mw.dto.OrgSearchWalletResponseDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchDto;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.dto.UserKycListData;
import com.finnomo.mw.dto.UserKycListPagingData;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.BaseException;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerWallet;
import com.finnomo.mw.model.JourneyCustomerIdMapping;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.JourneyCustomerIdMappingRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.search.service.SearchUserFactory;
import com.finnomo.mw.search.service.SearchUserService;
import com.finnomo.mw.search.service.SearchUserWallet;
import com.finnomo.mw.util.JourneyCodeUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SearchServiceImpl implements SearchService {

	@Autowired
	private CustomerProfileRepository customerProfileRepository;

	@Autowired
	private SearchUserFactory searchUserFactory;

	@Autowired
	private ResponseDTOBuilder responseDtoBuilder;

	@Autowired
	private WebClientUtility webClient;

	@Autowired
	private JourneyCodeUtility journeyCodeUtility;

	@Autowired
	private CustomerKycRepository customerKycRepository;

	@Autowired
	private SearchUserWallet searchUserWallet;

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepo;
	@Autowired
	private JourneyCustomerIdMappingRepository journeyCustomerIdMappingRepository;

	@Override
	public ResponseDTO searchSpecificDetail(HttpServletRequest request, SearchDto searchDto, Pageable pageable,
			SearchUserEnum searchUserEnum) {

		if (!SearchUserEnum.isValidSearch(searchDto.getUserType(), searchUserEnum)) {
			return responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		return search(request, searchDto, pageable, Arrays.asList(searchUserEnum));
	}

	@Override
	public ResponseDTO search(HttpServletRequest request, SearchDto searchDto, Pageable pageable) {
		return search(request, searchDto, pageable, SearchUserEnum.getSearches(searchDto.getUserType()));
	}

	private ResponseDTO search(HttpServletRequest request, SearchDto searchDto, Pageable pageable,
			List<SearchUserEnum> searches) {
		if (!StringUtils.isBlank(searchDto.getJourneyCode())) {
			Long customerId = journeyCodeUtility.getCustomerIdFromJourneyCode(searchDto.getJourneyCode());
			if (customerId != null)
				searchDto.addCustomerId(customerId);
			else
				log.info("JourneyCode is invalid or not active");
		}
		UserType userType = searchDto.getUserType();
		ResponseDTO responseDto = responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		log.info("adding customerId if from app");
		setAppCustomerId(request, searchDto);
		setCustomerIdOnCrNo(searchDto);
		CustomerProfilePagingDTO customerProfilePagingDTO = getProfiles(searchDto, pageable);
		responseDto.setPageData(customerProfilePagingDTO.getPageData());
		List<CustomerProfile> profiles = customerProfilePagingDTO.getProfiles();
		if (CollectionUtils.isEmpty(profiles)) {
			log.info("No profiles exists for Request: {}", searchDto);
			return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		//filer with creator merchant code
		log.info("creator merchant code : {}",searchDto.getCreatorMerchantCode());
		if(StringUtils.isNotEmpty(searchDto.getCreatorMerchantCode()))
		{
			profiles = profiles.stream()
					.filter(profile -> searchDto.getCreatorMerchantCode().equals(profile.getCreatorMerchantCode()))
					.collect(Collectors.toList());
			log.info("filtered list based on  CreatorMerchantCode: {}",profiles);
		}
		profiles = filterIncompleteProfiles(request,profiles);
		log.info("customer ids to search data : {}",
				profiles.stream().mapToLong(CustomerProfile::getCustomerId).toArray());
		log.info("Searches List {}", searches);
		List<SearchMasterDataObject> masterDataList = new ArrayList<>();
		for (CustomerProfile profile : profiles) {
			SearchMasterDataObject masterData = SearchMasterDataObject.getResponseMasterDataObject(userType);
			for (SearchUserEnum searchUserEnum : searches) {
				SearchUserService searchUserService = searchUserFactory.getInstance(searchUserEnum);
				if (searchUserService == null) {
					log.info("No implementation found for search: {}", searchUserEnum);
					continue;
				}
				try {
					searchUserService.search(request, profile, masterData);
				} catch (BaseException | ValidationException e) {
					log.info("Exception in CORE for searchUserEnum: {}, message: {}", searchUserEnum, e.getMessage());
				}
			}
			masterDataList.add(masterData);
		}

		Map<String, Object> responseMap = new HashMap<>();
		responseMap.put(SearchMasterDataObject.getResponseKey(userType), masterDataList);
		responseDto.setData(responseMap);
		return responseDto;
	}

	private void setCustomerIdOnCrNo(SearchDto searchDto) {
		if (StringUtils.isNotBlank(searchDto.getCrNo())) {
			log.info("searching is based on cr no: {}", searchDto.getCrNo());
			List<OrganizationDetails> orgDetails = organizationDetailsRepo.findAllByCrNo(searchDto.getCrNo());
			if (orgDetails != null) {
				List<Long> customerIds = orgDetails.stream().map(x -> x.getOrgId()).collect(Collectors.toList());
				searchDto.getCustomerIds().addAll(customerIds);
			}
		}

	}

	private void setAppCustomerId(HttpServletRequest request, SearchDto searchDto) {
		Long customerId = Utility.getCustomerId(request);
		if (Channel.APP.equals(Utility.getChannel(request)) && customerId != null) {
			log.info("app login customerId: {}", customerId);
			searchDto.addCustomerId(customerId);
		}
	}

	private CustomerProfilePagingDTO getProfiles(SearchDto searchDto, Pageable pageable) {
		CustomerProfilePagingDTO customerProfilePagingDTO = CustomerProfilePagingDTO.builder().build();
		List<UserSubType> excludeUserSubTypeList = searchDto.getExcludeUserSubType();
		if (excludeUserSubTypeList == null || excludeUserSubTypeList.isEmpty()) {
			if (StringUtils.isNotBlank(searchDto.getMobile())) {
				log.info("searching is based on mobile: {}", searchDto.getMobile());
				customerProfilePagingDTO.setProfiles(customerProfileRepository
						.findAllByUserTypeAndMobile(searchDto.getUserType(), searchDto.getMobile()));
			} else if (StringUtils.isNotBlank(searchDto.getEmail())) {
				log.info("searching is based on email: {}", searchDto.getEmail());
				customerProfilePagingDTO.setProfiles(customerProfileRepository
						.findAllByUserTypeAndEmail(searchDto.getUserType(), searchDto.getEmail()));
			} else if (!CollectionUtils.isEmpty(searchDto.getCustomerIds())) {
				log.info("searching is based on customerIds: {}", searchDto.getCustomerIds());
				customerProfilePagingDTO.setProfiles(customerProfileRepository
						.findAllByUserTypeAndCustomerIds(searchDto.getUserType(), searchDto.getCustomerIds()));
			} else if (!CollectionUtils.isEmpty(searchDto.getUserSubTypes())
					&& StringUtils.isNotBlank(searchDto.getName())) {
				log.info("searching is based on name and UserSubTypes: {}", searchDto.getName(),
						searchDto.getUserSubTypes());
				ResponseDTO responseDto = null;
				if (searchDto.getUserSubTypes().contains(UserSubType.ALL)) {
					responseDto = customerProfileRepository.findAllByUserTypeAndFirstName(searchDto.getUserType(),
							searchDto.getName(), pageable);
				} else {
					responseDto = customerProfileRepository.findAllByUserSubTypeAndFirstName(
							searchDto.getUserSubTypes(), searchDto.getName(), pageable);
				}

				customerProfilePagingDTO.setPageData(responseDto.getPageData());
				customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
			} else if (searchDto.getIdType() != null) {
				ResponseDTO responseDto = null;
				if (StringUtils.isNotBlank(searchDto.getIdNumber())) {
					log.info("searching is based on idType: {} and idNumber: {}", searchDto.getIdType(),
							searchDto.getIdNumber());
					responseDto = customerProfileRepository.findAllByUserTypeAndResidentIdTypeAndResidentIdNumber(
							searchDto.getUserType(), searchDto.getIdType(), searchDto.getIdNumber(), pageable);
				} else {
					log.info("searching is based on idType: {}", searchDto.getIdType());
					responseDto = customerProfileRepository.findAllByUserTypeAndResidentIdType(searchDto.getUserType(),
							searchDto.getIdType(), pageable);
				}
				customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
				customerProfilePagingDTO.setPageData(responseDto.getPageData());

			} else if (StringUtils.isNotBlank(searchDto.getName())
					&& CollectionUtils.isEmpty(searchDto.getUserSubTypes())) {
				log.info("searching is based on name: {}", searchDto.getName());
				if(UserType.ORGANIZATION.equals(searchDto.getUserType())){
					checkComputerCardAndOrgWithName(searchDto,customerProfilePagingDTO,pageable); 
				}else{
					ResponseDTO responseDto = customerProfileRepository
							.findAllByUserTypeAndFirstName(searchDto.getUserType(), searchDto.getName(), pageable);
					customerProfilePagingDTO.setPageData(responseDto.getPageData());
					customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
				}				
			} else if (!CollectionUtils.isEmpty(searchDto.getUserSubTypes())
					&& StringUtils.isBlank(searchDto.getName())) {
				log.info("searching is based on userSubTypes: {}", searchDto.getUserSubTypes());
				ResponseDTO responseDto = null;
				if (searchDto.getUserSubTypes().contains(UserSubType.ALL)) {
					responseDto = customerProfileRepository.findAllByUserType(searchDto.getUserType(), pageable);
				} else {
					responseDto = customerProfileRepository.findAllByUserTypeAndUserSubTypeIn(searchDto.getUserType(),
							searchDto.getUserSubTypes(), pageable);

				}
				customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
				customerProfilePagingDTO.setPageData(responseDto.getPageData());

			} else {
				log.info("getProfiles(), Invalid SearchDto, all fields blank");
				throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}

		} else // for m2m
		{
			UserSubType excludeUserSubType = excludeUserSubTypeList.get(0);
			if (StringUtils.isNotBlank(searchDto.getMobile())) {
				log.info("searching is based on mobile: {}", searchDto.getMobile());
				customerProfilePagingDTO.setProfiles(
						customerProfileRepository.findAllByUserTypeAndMobileAndUserSubTypeNotIn(searchDto.getUserType(),
								searchDto.getMobile(), excludeUserSubType));
			} else if (StringUtils.isNotBlank(searchDto.getEmail())) {
				log.info("searching is based on email: {}", searchDto.getEmail());
				customerProfilePagingDTO.setProfiles(customerProfileRepository
						.findAllByUserTypeAndEmailAndUserSubTypeNotIn(searchDto.getUserType(), searchDto.getEmail(), excludeUserSubType));
			} else if (!CollectionUtils.isEmpty(searchDto.getCustomerIds())) {
				log.info("searching is based on customerIds: {}", searchDto.getCustomerIds());
				customerProfilePagingDTO.setProfiles(customerProfileRepository
						.findAllByUserTypeAndCustomerIdsAndUserSubTypeNotIn(searchDto.getUserType(), searchDto.getCustomerIds(), excludeUserSubType));
			} else if (!CollectionUtils.isEmpty(searchDto.getUserSubTypes())
					&& StringUtils.isNotBlank(searchDto.getName())) {
				log.info("searching is based on name and UserSubTypes: {}", searchDto.getName(),
						searchDto.getUserSubTypes());
				ResponseDTO responseDto = null;
				if (searchDto.getUserSubTypes().contains(UserSubType.ALL)) {
					responseDto = customerProfileRepository.findAllByUserTypeAndFirstName(searchDto.getUserType(),
							searchDto.getName(), pageable);
				} else {
					responseDto = customerProfileRepository.findAllByUserSubTypeAndFirstName(
							searchDto.getUserSubTypes(), searchDto.getName(), pageable);
				}

				customerProfilePagingDTO.setPageData(responseDto.getPageData());
				customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
			} else if (searchDto.getIdType() != null) {
				ResponseDTO responseDto = null;
				if (StringUtils.isNotBlank(searchDto.getIdNumber())) {
					log.info("searching is based on idType: {} and idNumber: {}", searchDto.getIdType(),
							searchDto.getIdNumber());
					responseDto = customerProfileRepository.findAllByUserTypeAndResidentIdTypeAndResidentIdNumber(
							searchDto.getUserType(), searchDto.getIdType(), searchDto.getIdNumber(), pageable);
				} else {
					log.info("searching is based on idType: {}", searchDto.getIdType());
					responseDto = customerProfileRepository.findAllByUserTypeAndResidentIdType(searchDto.getUserType(),
							searchDto.getIdType(), pageable);
				}
				customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
				customerProfilePagingDTO.setPageData(responseDto.getPageData());

			} else if (StringUtils.isNotBlank(searchDto.getName())
					&& CollectionUtils.isEmpty(searchDto.getUserSubTypes())) {
				log.info("searching is based on name: {}", searchDto.getName());
				ResponseDTO responseDto = customerProfileRepository
						.findAllByUserTypeAndFirstNameAndUserSubTypeNotIn(searchDto.getUserType(), searchDto.getName(),excludeUserSubType, pageable);
				customerProfilePagingDTO.setPageData(responseDto.getPageData());
				customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
			} else if (!CollectionUtils.isEmpty(searchDto.getUserSubTypes())
					&& StringUtils.isBlank(searchDto.getName())) {
				log.info("searching is based on userSubTypes: {}", searchDto.getUserSubTypes());
				ResponseDTO responseDto = null;
				if (searchDto.getUserSubTypes().contains(UserSubType.ALL)) {
					responseDto = customerProfileRepository.findAllByUserType(searchDto.getUserType(), pageable);
				} else {
					responseDto = customerProfileRepository.findAllByUserTypeAndUserSubTypeIn(searchDto.getUserType(),
							searchDto.getUserSubTypes(), pageable);

				}
				customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
				customerProfilePagingDTO.setPageData(responseDto.getPageData());

			} else {
				log.info("getProfiles(), Invalid SearchDto, all fields blank");
				throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}

		}
		for (CustomerProfile profile : customerProfilePagingDTO.getProfiles()) {
			if (profile.getMobile().startsWith("D")) {
				profile.setIsDelinked(true);
			} else {
				profile.setIsDelinked(false);
			}
		}
		
		Collections.sort(customerProfilePagingDTO.getProfiles(), new Comparator<CustomerProfile>() {
			@Override
			public int compare(CustomerProfile o1, CustomerProfile o2) {
				// Check for nulls
				boolean isDeleted1 = (o1 != null && o1.getIsDeleted() != null) ? o1.getIsDeleted() : false;
				boolean isDeleted2 = (o2 != null && o2.getIsDeleted() != null) ? o2.getIsDeleted() : false;

				// Compare based on is_deleted in ascending order
				int deletedCompare = Boolean.compare(isDeleted1, isDeleted2);
				if (deletedCompare != 0) {
					return deletedCompare;
				} else {
					// Check for nulls
					Timestamp createdTimestamp1 = (o1 != null && o1.getCreatedTimestamp() != null)
							? o1.getCreatedTimestamp()
							: new Timestamp(0);
					Timestamp createdTimestamp2 = (o2 != null && o2.getCreatedTimestamp() != null)
							? o2.getCreatedTimestamp()
							: new Timestamp(0);

					// If is_deleted is equal, compare based on created_dateTime in descending order
					return createdTimestamp2.compareTo(createdTimestamp1);
				}
			}
		});

		
		return customerProfilePagingDTO;
	}

	@Override
	public ResponseDTO searchSpecificDetail(HttpServletRequest request, @Valid SearchDto searchDto,
			SearchUserEnum searchUserEnum, Pageable pageable) {
		if (!SearchUserEnum.isValidSearch(searchDto.getUserType(), searchUserEnum)) {
			return responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		return search(request, searchDto, Arrays.asList(searchUserEnum), pageable);
	}

	private ResponseDTO search(HttpServletRequest request, @Valid SearchDto searchDto, List<SearchUserEnum> searches,
			Pageable pageable) {
		String customerId = request.getHeader(ApplicationConstants.CUSTOMER_ID);
		boolean dateCheck = false;
		Timestamp startDateTime = null;
		Timestamp endDateTime = null;
		log.info("User enum list size : {}", searches.size());
		if (searchDto.getStartDate() != null) {
			startDateTime = new Timestamp(searchDto.getStartDate());
		}
		if (searchDto.getEndDate() != null) {

			Calendar calendar = Calendar.getInstance();
			Date endDate = new Date(searchDto.getEndDate());
			calendar.setTime(endDate);
			endDate = new Date(calendar.getTime().getTime());
			endDateTime = new Timestamp(endDate.getTime());
		}
		log.info("After conversion. StartDate : {} , EndDate :{}", startDateTime, endDateTime);

		if (startDateTime != null && endDateTime != null) {
			dateCheck = true;
		}

		if ((startDateTime == null && endDateTime != null) || (startDateTime != null && endDateTime == null)
				|| (endDateTime != null && endDateTime.before(startDateTime))) {
			log.info("Date mismatch. StartDate : {} , EndDate :{}", startDateTime, endDateTime);

			return responseDtoBuilder.build(ResponseCodeConstant.DATES_MISMATCH_CODE);
		}

		UserKycListPagingData userKycPagingDTO = UserKycListPagingData.builder().build();
		ResponseDTO responseDto = null;

		List<CustomerKyc> userKycList = null;
		try {
			if (dateCheck) {
				responseDto = customerKycRepository.findAllByUserTypeAndTicketIdNotNullAndCreationDateTimeBetween(
						customerId, searchDto, startDateTime, endDateTime, pageable);
			} else {
				responseDto = customerKycRepository.findAllByUserTypeAndTicketIdOrMobileOrName(customerId, searchDto,
						pageable);
			}
			userKycList = webClient.getInstances(responseDto, CustomerKyc.class);
		} catch (BaseException e) {
			log.info("Exception in CORE on fetching user kyc list by userType : {}, message: {}",
					searchDto.getUserType(), e.getMessage());
			return responseDtoBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}

		if (userKycList == null || userKycList.isEmpty()) {
			log.info("No customer kyc exists for Request: {}", searchDto);
			return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}

		List<UserKycListData> userKycListData = new ArrayList<>();
		for (CustomerKyc customerKyc : userKycList) {
			CustomerProfile userProfile = null;
			try {
				userProfile = customerProfileRepository.findByCustomerId(customerKyc.getCustomerId());
			} catch (BaseException e) {
				log.info("Exception in CORE on fetching customer id : {}, message: {}", customerKyc.getCustomerId(),
						e.getMessage());
			}
			if (userProfile == null) {
				// Skip this entry for no customer present on system
				userProfile = new CustomerProfile();
			}
			UserKycListData kycListData = new UserKycListData(customerKyc, userProfile);
			userKycListData.add(kycListData);
		}
		userKycPagingDTO.setKycList(userKycListData);
		userKycPagingDTO.setPageData(responseDto.getPageData());

		return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, userKycPagingDTO);
	}

	@Override
	public ResponseDTO searchWalletDetails(HttpServletRequest request, SearchDto searchDto, Pageable pageable) {
		ResponseDTO responseDto = responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		CustomerProfilePagingDTO customerProfilePagingDTO = getProfiles(searchDto, pageable);
		responseDto.setPageData(customerProfilePagingDTO.getPageData());
		List<CustomerProfile> profiles = customerProfilePagingDTO.getProfiles();
		if (CollectionUtils.isEmpty(profiles)) {
			log.info("No profiles exists for Request: {}", searchDto);
			return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}
		log.info("customer ids to search data : {}",
				profiles.stream().mapToLong(CustomerProfile::getCustomerId).toArray());

		List<CustomerWallet> wallets = new ArrayList<>();
		for (CustomerProfile profile : profiles) {
			try {
				CustomerWallet customerWallet = searchUserWallet.search(profile);
				if (customerWallet != null)
					wallets.add(customerWallet);
			} catch (BaseException | ValidationException e) {
				log.info("Exception in CORE, message: {}", e.getMessage());
			}
		}

		if (CollectionUtils.isEmpty(wallets)) {
			log.info("No wallets exists for Request: {}", searchDto);
			return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}

		Object data = null;
		if (UserType.ORGANIZATION.equals(searchDto.getUserType())) {
			log.info("org Wallets");
			data = OrgSearchWalletResponseDto.builder().orgWallets(wallets).build();
		} else {
			log.info("customer Wallets");
			data = CustomerSearchWalletResponseDto.builder().customerWallets(wallets).build();
		}
		responseDto.setData(data);
		return responseDto;
	}
	
	private List<CustomerProfile> filterIncompleteProfiles(HttpServletRequest request, List<CustomerProfile> profiles) {
		try {
			List<Long> customerIds = profiles.stream().map(CustomerProfile::getCustomerId).collect(Collectors.toList());
			List<JourneyCustomerIdMapping> journeycodeList = journeyCustomerIdMappingRepository.findByCustomerIds(request, customerIds);
			log.info("Fteched list : {}",journeycodeList);
//			if(!CollectionUtils.isEmpty(journeycodeList)) {
//				journeycodeList = journeycodeList.stream()
//						.filter(mapping -> mapping.getStatus() == JourneyCustomerIdMapping.JourneyStatus.ACTIVE)
//						.collect(Collectors.toList());
//				final List<JourneyCustomerIdMapping> finalActiveJourneyCodes = journeycodeList;
//				log.info("finalActiveJourneyCodes list : {}",finalActiveJourneyCodes);
//				if(!CollectionUtils.isEmpty(finalActiveJourneyCodes)) {
//					return profiles.stream()
//							.filter(profile -> finalActiveJourneyCodes.stream()
//									.noneMatch(mapping -> mapping.getCustomerId() == profile.getCustomerId()))
//							.collect(Collectors.toList());
//				}
//				
//			}
//			return profiles;
			if (!CollectionUtils.isEmpty(journeycodeList)) {
				log.info("filtering active journeyCodes");
				List<JourneyCustomerIdMapping> activeJourneyCodes = new ArrayList<>();
				for (JourneyCustomerIdMapping mapping : journeycodeList) {
					if (mapping.getStatus() == JourneyCustomerIdMapping.JourneyStatus.ACTIVE) {
						activeJourneyCodes.add(mapping);
					}
				}

				log.info("Active journey codes list: {}", activeJourneyCodes);

				if (!CollectionUtils.isEmpty(activeJourneyCodes)) {
					List<CustomerProfile> filteredProfiles = new ArrayList<>();
					for (CustomerProfile profile : profiles) {
						boolean found = false;
						log.info("profile : {}",profile);
						for (JourneyCustomerIdMapping mapping : activeJourneyCodes) {
							log.info("journey code customerId : {} , profile custid : {} ",mapping.getCustomerId(),profile.getCustomerId());
							if (mapping.getCustomerId().equals(profile.getCustomerId())) {
								log.info("Active journey codes Exisist with details: {}", mapping);
								found = true;
								break;
							}
						}
						if (!found) {
							log.info("not found with profile : {}",profile);
							filteredProfiles.add(profile);
						}
					}
					log.info("profile after filter : {}",filteredProfiles);
					return filteredProfiles;
				}
			}
			log.info("profile with no filter filter : {}",profiles);
			return profiles;

		}
		catch (Exception e) {
			log.error("filterIncompleteProfiles error : {}",e.getLocalizedMessage());
			return profiles;
		}
		
	}

	private void checkComputerCardAndOrgWithName(SearchDto searchDto,
			CustomerProfilePagingDTO customerProfilePagingDTO, Pageable pageable) {
		try {
			OrgCC orgCCRequest = OrgCC.builder().ccName(searchDto.getName()).build();
			List<OrgCC> orgCCList = webClient.getActiveCCDetails(orgCCRequest);
			log.info("orgCCList : {}", orgCCList);
			if (!CollectionUtils.isEmpty(orgCCList)) {
				List<Long> orgIds = orgCCList.stream().map(OrgCC::getOrgId).distinct().collect(Collectors.toList());
				ResponseDTO responseDto = customerProfileRepository.findAllByUserTypeAndCustomerIdsOrName(
						UserType.ORGANIZATION,
						orgIds, searchDto.getName(), pageable);
				customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
				customerProfilePagingDTO.setPageData(responseDto.getPageData());
			} else {
				ResponseDTO responseDto = customerProfileRepository
						.findAllByUserTypeAndFirstName(searchDto.getUserType(), searchDto.getName(), pageable);
				customerProfilePagingDTO.setPageData(responseDto.getPageData());
				customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
			}
		} catch (Exception e) {
			log.error("checkComputerCardAndOrgWithName error : {}", ExceptionUtils.getMessage(e));
		}
	}

}