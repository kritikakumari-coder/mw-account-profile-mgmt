package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.CustomerProfilePagingDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchDto;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.BaseException;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.search.service.SearchUserFactory;
import com.finnomo.mw.search.service.SearchUserService;
import com.finnomo.mw.util.JourneyCodeUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;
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

	@Override
	public ResponseDTO searchSpecificDetail(HttpServletRequest request, SearchDto searchDto, Pageable pageable,
			SearchUserEnum searchUserEnum) {

		if (!SearchUserEnum.isValidSearch(searchDto.getUserType(), searchUserEnum)) {
			return responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		return search(request, searchDto, pageable, Arrays.asList(searchUserEnum));
	}

	{

	}

	@Override
	public ResponseDTO search(HttpServletRequest request, SearchDto searchDto, Pageable pageable) {
		return search(request, searchDto, pageable, SearchUserEnum.getSearches(searchDto.getUserType()));
	}

	private ResponseDTO search(HttpServletRequest request, SearchDto searchDto, Pageable pageable,
			List<SearchUserEnum> searches) {
		if(!StringUtils.isBlank(searchDto.getJourneyCode())) {
			Long customerId = journeyCodeUtility.getCustomerIdFromJourneyCode(searchDto.getJourneyCode());
			if(customerId!=null)searchDto.addCustomerId(customerId);
			else log.info("JourneyCode is invalid or not active");
		}
		UserType userType = searchDto.getUserType();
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
				} catch (BaseException e) {
					log.info("Exception in CORE for searchUserEnum: {}, message: {}", searchUserEnum, e.getMessage());
				}
			}
			masterDataList.add(masterData);
		}
		Map<String,Object> hm=new HashMap<>();
		hm.put("customerList", masterDataList);
		responseDto.setData(hm);
		return responseDto;
	}

	private CustomerProfilePagingDTO getProfiles(SearchDto searchDto, Pageable pageable) {
		CustomerProfilePagingDTO customerProfilePagingDTO = CustomerProfilePagingDTO.builder().build();
		if (StringUtils.isNotBlank(searchDto.getMobile())) {
			log.info("searching is based on mobile: {}", searchDto.getMobile());
			customerProfilePagingDTO.setProfiles(customerProfileRepository
					.findAllByUserTypeAndMobile(searchDto.getUserType(), searchDto.getMobile()));
		} else if (StringUtils.isNotBlank(searchDto.getEmail())) {
			log.info("searching is based on email: {}", searchDto.getEmail());
			customerProfilePagingDTO.setProfiles(
					customerProfileRepository.findAllByUserTypeAndEmail(searchDto.getUserType(), searchDto.getEmail()));
		} else if (!CollectionUtils.isEmpty(searchDto.getCustomerIds())) {
			log.info("searching is based on customerIds: {}", searchDto.getCustomerIds());
			customerProfilePagingDTO.setProfiles(customerProfileRepository
					.findAllByUserTypeAndCustomerIds(searchDto.getUserType(), searchDto.getCustomerIds()));
		} else if (!CollectionUtils.isEmpty(searchDto.getUserSubTypes())) {
			log.info("searching is based on userSubTypes: {}", searchDto.getUserSubTypes());
			ResponseDTO responseDto = customerProfileRepository
					.findAllByUserTypeAndUserSubTypeIn(searchDto.getUserType(), searchDto.getUserSubTypes(), pageable);
			customerProfilePagingDTO.setProfiles(webClient.getInstances(responseDto, CustomerProfile.class));
			customerProfilePagingDTO.setPageData(responseDto.getPageData());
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

		} else {
			log.info("getProfiles(), Invalid SearchDto, all fields blank");
			throw new ValidationException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
		return customerProfilePagingDTO;
	}

}
