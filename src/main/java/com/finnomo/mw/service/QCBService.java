package com.finnomo.mw.service;

import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RegulatoryRequest;

public interface QCBService {

	boolean closeCustomerAtQcb(RegulatoryRequest qcbRequest, CustomerProfile profile);

	RegulatoryRequest saveQcbRequestDetails(RegulatoryRequest qcbRequest);

	void closeCustomerRecord(RegulatoryRequest qcbRequest, CustomerProfile profile);

}
