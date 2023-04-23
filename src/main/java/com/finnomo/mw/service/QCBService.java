package com.finnomo.mw.service;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RegulatoryRequest;

public interface QCBService {

	boolean closeCustomerAtQcb(RegulatoryRequest qcbRequest, CustomerProfile profile);

	RegulatoryRequest saveQcbRequestDetails(RegulatoryRequest qcbRequest);

	void closeCustomerRecord(RegulatoryRequest qcbRequest, CustomerProfile profile);

	void openCustomerAccount(RegulatoryRequest qcbRequest, CustomerProfile profile);

	ResponseDTO proceedForRegistration(Long requestId, Channel channel, RegulatoryRequest qcbRequest,
			CustomerProfile profile);

	void processQCBRegistrationRequest(Long requestId, Channel channel, RegulatoryRequest qcbRequest,
			CustomerProfile profile);

	RegulatoryRequest recordQcbRequestDetails(Long requestId, String module, ActionType qcbAction, Long customerId,
			String transactionId, Object dto);

}
