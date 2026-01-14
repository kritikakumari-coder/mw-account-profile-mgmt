package com.finnomo.mw.service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.finnomo.mw.dto.*;
import com.finnomo.mw.repo.CustomerWalletRepository;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.BaseException;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.fetch.service.FetchUserFactory;
import com.finnomo.mw.fetch.service.FetchUserService;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerWallet;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FetchServiceImpl implements FetchService {

	@Autowired
	private FetchUserFactory fetchUserFactory;

	@Autowired
	private ResponseDTOBuilder responseDtoBuilder;
	
	@Autowired
	private CustomerProfileRepository customerProfileRepository;

    @Autowired
    private CustomerWalletRepository customerWalletRepository;
	

	@Override
	public ResponseDTO fetchSpecificDetail(HttpServletRequest request, FetchDto fetchDto,
			SearchUserEnum searchUserEnum,Pageable pageable) {

		if (!SearchUserEnum.isValidSearch(fetchDto.getUserType(), searchUserEnum)) {
			return responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		return fetch(request, fetchDto, Arrays.asList(searchUserEnum),pageable);
	}

	@Override
	public ResponseDTO fetch(HttpServletRequest request, FetchDto fetchDto) {
		return fetch(request, fetchDto, SearchUserEnum.getSearches(fetchDto.getUserType()), null);
	}

	private ResponseDTO fetch(HttpServletRequest request, FetchDto fetchDto,List<SearchUserEnum> searches,Pageable pageable) {
		UserType userType = fetchDto.getUserType();
		log.info("UserType is :{}", userType);
		ResponseDTO responseDto = responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		FetchMasterDataObject masterData = FetchMasterDataObject.getResponseMasterDataObject(userType);
		if (Channel.APP.equals(Utility.getChannel(request))
				&& Utility.getCustomerId(request)!=null) {
			fetchDto.setOrganizationId(request.getHeader(ApplicationConstants.CUSTOMER_ID));
			log.info("Fetching for customerid : {} from header ", fetchDto.getOrganizationId());
		}
			if(fetchDto.getOrganizationId()!=null) request.setAttribute(ApplicationConstants.CUSTOMER_ID, Long.valueOf(fetchDto.getOrganizationId()));
		for (SearchUserEnum searchUserEnum : searches) {
			FetchUserService fetchUserService = fetchUserFactory.getInstance(searchUserEnum);
			if (fetchUserService == null) {
				log.info("No implementation found for search: {}", searchUserEnum);
				continue;
			}
			try {
				fetchUserService.fetch(request, fetchDto, masterData,pageable);
			} catch (BaseException e) {
				log.info("Exception in CORE for searchUserEnum: {}, message: {}", searchUserEnum, e.getMessage());
			}
		}
		responseDto.setData(masterData);
		return responseDto;
	}

	
	@Override
	public ResponseDTO fetchSpecificDetail(HttpServletRequest request, @Valid FetchDto fetchDto,
			SearchUserEnum searchUserEnum) {
		if (!SearchUserEnum.isValidSearch(fetchDto.getUserType(), searchUserEnum)) {
			return responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		return fetchDetails(request, fetchDto, Arrays.asList(searchUserEnum));
	}

	private ResponseDTO fetchDetails(HttpServletRequest request, @Valid FetchDto fetchDto, List<SearchUserEnum> searches) {
		CustomerProfile customerProfile = null;
		
		if (StringUtils.isNotBlank(fetchDto.getCustomerId()) && StringUtils.isNotEmpty(fetchDto.getCustomerId())
				&& fetchDto.getCustomerId() != null) {
			log.info("profile searching is based on customerId: {}", fetchDto.getCustomerId());
			customerProfile = customerProfileRepository
					.findByCustomerId(Long.valueOf(fetchDto.getCustomerId()));
		}
		else if (StringUtils.isNotBlank(fetchDto.getMobile())) {
			log.info("searching is based on mobile: {}", fetchDto.getMobile());
			customerProfile = customerProfileRepository
					.findFirstByMobileAndUserTypeAndUserSubType(fetchDto.getMobile(),fetchDto.getUserType(),fetchDto.getUserSubType());
		} else if (StringUtils.isNotBlank(fetchDto.getEmailId())) {
			log.info("searching is based on email: {}", fetchDto.getEmailId());
			customerProfile = getCustomerProfile(
					customerProfileRepository.findAllByUserTypeAndEmail(fetchDto.getUserType(), fetchDto.getEmailId()));
		} else {
			log.info("getProfiles(), Invalid SearchDto, all fields blank");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		if (customerProfile == null) {
			log.info("No profiles exists for Request: {}", fetchDto);
			return responseDtoBuilder.build(ResponseCodeConstant.NUMBER_NOT_VALID);
		}
		log.info("customer ids to search data : {}", customerProfile.getCustomerId());
		
		CustomerWallet customerWallet = null;
		for (SearchUserEnum searchUserEnum : searches) {
			FetchUserService fetchUserService = fetchUserFactory.getInstance(searchUserEnum);
			if (fetchUserService == null) {
				log.info("No implementation found for fetch: {}", searchUserEnum);
				continue;
			}
			try {
				customerWallet = (CustomerWallet)fetchUserService.fetch(request, customerProfile);
			} catch (BaseException e) {
				log.info("Exception in CORE for searchUserEnum: {}, message: {}", searchUserEnum, e.getMessage());
			}
		}

		if (customerWallet == null) {
			log.info("No customerWallet exists for Request: {}", fetchDto);
			return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
		}

		return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, customerWallet);
	}

	private CustomerProfile getCustomerProfile(List<CustomerProfile> findAllByUserTypeAndMobile) {
		if(!CollectionUtils.isEmpty(findAllByUserTypeAndMobile)) {
			return findAllByUserTypeAndMobile.get(0);
		}
		return null;
	}

	@Override
	public ResponseEntity<Object> fetchOrgSubType(HttpServletRequest request,
			@Valid FetchOrgSubTypeDTO orgSubTypeDTO) {
		Long requestId = Utility.getRequestId(request);
		ResponseDTO responseDTO = null;

		try {
			String username = orgSubTypeDTO.getUserName();

			log.info(ApplicationConstants.LOG_PREFIX + " mobile:{}", APIConstants.FETCH_ORG_SUB_TYPES, requestId, null,
					username);

			List<CustomerProfile> profiles = null;
			if (StringUtils.isNumeric(username)) {
				profiles = customerProfileRepository.findAllByMobileAndIsEnabled(username, true);
			} else {
				profiles = customerProfileRepository.findAllByFirstNameIgnoreCaseAndIsEnabled(username, true);
			}
			// removed profiles with usersubtype SELF
			if (profiles != null) {
				
				profiles = profiles.stream().filter(t -> !(UserSubType.SELF.equals(t.getUserSubType()) || UserType.STORE.equals(t.getUserType())))
						.collect(Collectors.toList());
			}

			if (profiles == null) {
				log.info(ApplicationConstants.LOG_PREFIX + " mobile:{}, No profiles found",
						APIConstants.FETCH_ORG_SUB_TYPES, requestId, null, username);

				responseDTO = responseDtoBuilder.build(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_PROFILE_FOUND_CODE);
			} else {
				List<CustomerProfileDTO> expectedProfiles = profiles.stream()
						.map(profile -> getCustomerProfileDTO(profile))
						.collect(Collectors.toList());

				if (expectedProfiles.isEmpty()) {
					log.info(
							ApplicationConstants.LOG_PREFIX
									+ " mobile:{}, No profile with smallShop merchant or merchant userSubType",
							APIConstants.FETCH_ORG_SUB_TYPES, requestId, null, username);

					responseDTO = responseDtoBuilder.build(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_PROFILE_FOUND_CODE);
				} else {
					responseDTO = responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE,
							CustomerProfileListDataObject.builder().profileList(expectedProfiles).build());
				}
			}

			log.info(ApplicationConstants.LOG_PREFIX + " mobile:{},expected profiles found profiles found",
					APIConstants.FETCH_ORG_SUB_TYPES, requestId, null, username);

			return new ResponseEntity<>(responseDTO, HttpStatus.OK);

		} catch (Exception e) {
			log.info(ApplicationConstants.LOG_PREFIX + ",Error Occured with error:{}", APIConstants.FETCH_ORG_SUB_TYPES,
					requestId, null, ExceptionUtils.getMessage(e));
			return new ResponseEntity<>(responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE),
					HttpStatus.OK);
		}
	}

    @Override
    public ResponseDTO fetchAdjustmentUserDetails(AdjustmentUserDetailsDTO adjustmentUserDetailsDTO) {
        CustomerProfile customerProfile = null;
        CustomerWallet customerWallet = null;
        if (StringUtils.isNotBlank(adjustmentUserDetailsDTO.getCustomerId()) && StringUtils.isNotEmpty(adjustmentUserDetailsDTO.getCustomerId())
                && adjustmentUserDetailsDTO.getCustomerId() != null) {
            log.info("adjustment details searching is based on customerId: {}", adjustmentUserDetailsDTO.getCustomerId());
            customerProfile = customerProfileRepository
                    .findByCustomerId(Long.valueOf(adjustmentUserDetailsDTO.getCustomerId()));
            if (null != customerProfile) {
                customerWallet = customerWalletRepository.findByCustomerId(customerProfile.getCustomerId());
            }
        }
        else if (StringUtils.isNotBlank(adjustmentUserDetailsDTO.getMobileNumber())) {
            log.info("searching is based on customer mobile: {}", adjustmentUserDetailsDTO.getMobileNumber());
            customerProfile = customerProfileRepository
                    .findFirstByMobileAndUserTypeAndUserSubType(adjustmentUserDetailsDTO.getMobileNumber(),
                            UserType.CUSTOMER, UserSubType.SELF);
            if (null != customerProfile) {
                customerWallet = customerWalletRepository.findByCustomerId(customerProfile.getCustomerId());
            }
        } else if (StringUtils.isNotBlank(adjustmentUserDetailsDTO.getWalletId())) {
            log.info("searching is based on wallet id: {}", adjustmentUserDetailsDTO.getWalletId());
            customerWallet = customerWalletRepository.findByCustomerWalletId(Long
                    .valueOf(adjustmentUserDetailsDTO.getWalletId()));
            if (null != customerWallet) {
                customerProfile = customerProfileRepository
                        .findByCustomerId(customerWallet.getCustomerId());
            }

        }
        if (customerProfile == null || customerWallet == null) {
            return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
        }
        AdjustmentUserDetailsDTO adjustmentUserDetailsResponse = AdjustmentUserDetailsDTO.builder()
                .customerId(String.valueOf(customerProfile.getCustomerId()))
                .mobileNumber(customerProfile.getMobile())
                .walletId(String.valueOf(customerWallet.getCustomerWalletId()))
                .userName(customerProfile.getFullName())
                .userType(customerProfile.getUserType().name())
                .build();
        return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, adjustmentUserDetailsResponse);
    }


    private CustomerProfileDTO getCustomerProfileDTO(CustomerProfile profile) {
		return CustomerProfileDTO.builder().residentId(profile.getResidentId())
				.residentIdType((profile.getResidentIdType() != null) ? profile.getResidentIdType().name() : null)
				.email(profile.getEmail()).mobile(profile.getMobile())
				.gender(profile.getGender()).firstName(profile.getFirstName()).middelName(profile.getMiddelName())
				.lastName(profile.getLastName())
				.customerLanguage(profile.getCustomerLanguage()).customerNationality(profile.getCustomerNationality())
				.userType(profile.getUserType().name()).taxAccountNumber(profile.getTaxAccountNumber())
				.amlCheckDateTime(profile.getAmlCheckDateTime()).referenceId(profile.getReferenceId())
				.isEmailVerified(profile.getIsEmailVerified()).fatherName(profile.getFatherName())
				.passPortNum(profile.getPassPortNum())
				.customerType((profile.getCustomerType() != null) ? profile.getCustomerType().name() : null)
				.appLanguage(profile.getAppLanguage()).qatarVisaNumber(profile.getQatarVisaNumber())
				.serviceNumber(profile.getServiceNumber())
				.commercialRegistrationNumber(profile.getCommercialRegistrationNumber())
				.profession(profile.getProfession()).expectedIncome(profile.getExpectedIncome())
				.sponsor(profile.getSponsor()).delinkStatus(false).updateTimestamp(profile.getUpdateTimestamp())
				.userSubType(profile.getUserSubType())
				.build();
	}

}
