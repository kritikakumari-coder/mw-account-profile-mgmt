package com.finnomo.mw.service;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CBConstants;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.model.RegulatoryRequest;
import com.finnomo.mw.repo.RegulatoryRequestRepository;
import com.google.gson.Gson;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RegulatoryServiceImpl implements RegulatoryService {

	@Autowired
	private RegulatoryRequestRepository regulatoryRequestRepo;

	@Override
	public RegulatoryRequest getQcbRegistrationRequestDetails(Long customerId) {
		return regulatoryRequestRepo.findFirstByCustomerIdAndAction(customerId, ActionType.REGISTRATION);
	}

	@Override
	public RegulatoryRequest saveQcbRequestDetails(RegulatoryRequest qcbRequest) {
		try {
			return regulatoryRequestRepo.saveAndFlush(qcbRequest);
		} catch (Exception e) {
			log.error(CBConstants.EXCEPTION_LOG, ExceptionUtils.getStackTrace(e));
		}
		return null;
	}

	@Override
	public RegulatoryRequest recordQcbRequestDetails(Long requestId, String module, ActionType qcbAction,
			Long customerId, String transactionId, Object dto) {
		String dtoJson = null;
		String dtoType = null;
		if (dto != null) {
			Gson gson = new Gson();
			dtoJson = gson.toJson(dto);
			dtoType = dto.getClass().getTypeName();
		}
		return RegulatoryRequest.builder().requestId(requestId).moduleName(module).action(qcbAction)
				.status(ThirdPartyStatus.INPROCESS).customerId(customerId).retryCounter(0).dtoType(dtoType)
				.dtoData(dtoJson).transactionId(transactionId).build();
	}

}
