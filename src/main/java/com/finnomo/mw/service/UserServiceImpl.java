package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.ModuleName;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RegulatoryRequest;
import com.finnomo.mw.util.ResponseDTOBuilder;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private QCBServiceImpl qcbService;

	@Autowired
	WebClient.Builder webClientBuilder;

	@Autowired
	private RegulatoryService regulatoryService;

	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Override
	public ResponseDTO deregisterAtQcb(String api, Long requestId, CustomerProfile profile, ModuleName moduleName) {
		RegulatoryRequest qcbRegistrationRequestDetails = regulatoryService
				.getQcbRegistrationRequestDetails(profile.getCustomerId());
		if (qcbRegistrationRequestDetails != null
				&& qcbRegistrationRequestDetails.getStatus().equals(ThirdPartyStatus.SUCCESS)) {
			RegulatoryRequest qcbDetails = regulatoryService.recordQcbRequestDetails(requestId, moduleName.name(),
					ActionType.DE_REGISTRATION, profile.getCustomerId(), null, null);

			regulatoryService.saveQcbRequestDetails(qcbDetails);
			log.info(ApplicationConstants.LOG_PREFIX + "QcbRequestDetails for deleting account at qcb: ", api,
					requestId, profile.getCustomerId(), qcbDetails);
			if (!qcbService.closeCustomerAtQcb(qcbDetails, profile)) {
				return null;
			}
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		} else {
			log.info(ApplicationConstants.LOG_PREFIX, " Not registered on QCB so skipping QCB", api, requestId,
					profile.getCustomerId());
			return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
		}
	}

}
