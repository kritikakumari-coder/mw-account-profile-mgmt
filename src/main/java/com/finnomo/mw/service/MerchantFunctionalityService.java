package com.finnomo.mw.service;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.ResponseDTO;

public interface MerchantFunctionalityService {

	ResponseDTO updateMerchantFunctionality(HttpServletRequest request, Long orgId, Map<String, Boolean> functionalities);
	ResponseDTO fetchMerchantFunctionality(HttpServletRequest request, Long orgId);

}
