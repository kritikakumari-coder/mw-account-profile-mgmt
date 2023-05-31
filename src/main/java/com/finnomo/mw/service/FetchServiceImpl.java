package com.finnomo.mw.service;

import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.SearchUserEnum;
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
		ResponseDTO responseDto = responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		FetchMasterDataObject masterData = FetchMasterDataObject.getResponseMasterDataObject(userType);
		if (Channel.APP.equals(Utility.getChannel(request))
				&& !StringUtils.isEmpty(request.getHeader(ApplicationConstants.CUSTOMER_ID))) {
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
		if (StringUtils.isNotBlank(fetchDto.getMobile())) {
			log.info("searching is based on mobile: {}", fetchDto.getMobile());
			customerProfile = getCustomerProfile(customerProfileRepository
					.findAllByUserTypeAndMobile(fetchDto.getUserType(), fetchDto.getMobile()));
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
			return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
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

}
