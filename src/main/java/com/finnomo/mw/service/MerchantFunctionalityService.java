package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.MerchantFunctionality;

public interface MerchantFunctionalityService {

	ResponseDTO updateMerchantFunctionality(HttpServletRequest request, Long orgId, List<MerchantFunctionality> functionalities);
	ResponseDTO fetchMerchantFunctionality(HttpServletRequest request, Long orgId);
	ResponseDTO fetchMerchantFunctionality(HttpServletRequest request, Long orgId, String channel);
	ResponseDTO updateFunctionalities(Long orgId, List<MerchantFunctionality> functionalities, Long agentId);
}
