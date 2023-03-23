package com.finnomo.mw.service;

import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.model.RegulatoryRequest;

public interface RegulatoryService {

	RegulatoryRequest getQcbRegistrationRequestDetails(Long customerId);

	RegulatoryRequest recordQcbRequestDetails(Long requestId, String module, ActionType qcbAction, Long customerId,
			String transactionId, Object dto);

	RegulatoryRequest saveQcbRequestDetails(RegulatoryRequest qcbRequest);

}
