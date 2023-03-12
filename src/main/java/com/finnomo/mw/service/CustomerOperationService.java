package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.model.CustomerOperationLogging.OperationStatus;
import com.finnomo.mw.model.CustomerOperationLogging.OperationType;
import com.finnomo.mw.model.CustomerProfile;

/**
 * @author sagar.kalra
 */

public interface CustomerOperationService {

	public void saveUpdateCustomerOperations(HttpServletRequest request, CustomerProfile customerProfile,
			OperationStatus operationStatus, OperationType operationType);

}
