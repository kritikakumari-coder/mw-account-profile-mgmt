package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.SearchUserEnum;

public interface FetchService {

	ResponseDTO fetchSpecificDetail(HttpServletRequest request, FetchDto fetchDto,
			SearchUserEnum searchUserEnum);

	ResponseDTO fetch(HttpServletRequest request, FetchDto fetchDto);

}
