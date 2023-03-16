package com.finnomo.mw.service;

import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.BaseException;
import com.finnomo.mw.fetch.service.FetchUserFactory;
import com.finnomo.mw.fetch.service.FetchUserService;
import com.finnomo.mw.util.ResponseDTOBuilder;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FetchServiceImpl implements FetchService {

	@Autowired
	private FetchUserFactory fetchUserFactory;

	@Autowired
	private ResponseDTOBuilder responseDtoBuilder;

	@Override
	public ResponseDTO fetchSpecificDetail(HttpServletRequest request, FetchDto fetchDto,
			SearchUserEnum searchUserEnum) {

		if (!SearchUserEnum.isValidSearch(fetchDto.getUserType(), searchUserEnum)) {
			return responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}

		return fetch(request, fetchDto, Arrays.asList(searchUserEnum));
	}

	@Override
	public ResponseDTO fetch(HttpServletRequest request, FetchDto fetchDto) {
		return fetch(request, fetchDto, SearchUserEnum.getSearches(fetchDto.getUserType()));
	}

	private ResponseDTO fetch(HttpServletRequest request, FetchDto fetchDto,List<SearchUserEnum> searches) {
		UserType userType = fetchDto.getUserType();
		ResponseDTO responseDto = responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		FetchMasterDataObject masterData = FetchMasterDataObject.getResponseMasterDataObject(userType);
		for (SearchUserEnum searchUserEnum : searches) {
			FetchUserService fetchUserService = fetchUserFactory.getInstance(searchUserEnum);
			if (fetchUserService == null) {
				log.info("No implementation found for search: {}", searchUserEnum);
				continue;
			}
			try {
				fetchUserService.fetch(request, fetchDto, masterData);
			} catch (BaseException e) {
				log.info("Exception in CORE for searchUserEnum: {}, message: {}", searchUserEnum, e.getMessage());
			}
		}
		responseDto.setData(masterData);
		return responseDto;
	}

}
