package com.finnomo.mw.service;

import static com.finnomo.mw.repo.CustomerProfileRepository.DEVICE_CHANGE_COUNTER;
import static com.finnomo.mw.repo.CustomerProfileRepository.FORGOT_PASSCODE_COUNTER;
import static com.finnomo.mw.repo.CustomerProfileRepository.INVALID_LOGIN_COUNTER;
import static com.finnomo.mw.repo.CustomerProfileRepository.KYC_UPDATE_COUNTER;
import static com.finnomo.mw.repo.CustomerProfileRepository.ONLINE_VERIFICATION_COUNTER;
import static com.finnomo.mw.repo.CustomerProfileRepository.PASSCODE_CHANGE_COUNTER;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.model.CustomerOperationLogging;
import com.finnomo.mw.model.CustomerOperationLogging.OperationStatus;
import com.finnomo.mw.model.CustomerOperationLogging.OperationType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerOperationRepository;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class CustomerOperationServiceImpl implements CustomerOperationService {

	@Autowired
	private WebClientUtility webClient;

	@Autowired
	private CustomerOperationRepository customerOperationRepository;

	@Override
	public void saveUpdateCustomerOperations(HttpServletRequest request, CustomerProfile customerProfile,
			OperationStatus operationStatus, OperationType operationType) {
		CustomerOperationLogging operation = CustomerOperationLogging.builder()
				.customerId(customerProfile.getCustomerId()).mobile(customerProfile.getMobile())
				.operationStatus(operationStatus).operationType(operationType).build();

		if (request != null) {
			operation.setChannel(Utility.getChannel(request).name());
			operation.setDeviceId(Utility.getDeviceId(request));
			operation.setRequestIp(request.getRemoteAddr());
			operation.setVersion(Utility.getAppVersion(request));
			operation.setLanguage(Utility.getRequestLang(request));
			operation.setLocation(Utility.getLocation(request));
			operation.setDeviceType(Utility.getDeviceType(request));
		}

		log.info("saveCustomerOperations, Operation Prepared {}", operation);

		customerOperationRepository.saveAndFlush(operation);
		updateCounter(customerProfile, operationStatus, operationType);
	}

	private void updateCounter(CustomerProfile customerProfile, OperationStatus operationStatus,
			OperationType operationType) {
		Map<String, Object> updates = new HashMap<>();
		if (OperationStatus.SUCCESS.equals(operationStatus)) {
			updateProfileCounter(customerProfile, operationType, updates);
		}
		if (OperationStatus.FAILURE.equals(operationStatus) && OperationType.LOGIN_ATTEMPT.equals(operationType)) {
			Integer count = Optional.ofNullable(customerProfile.getInvalidLoginCounter()).orElse(0);
			updates.put(INVALID_LOGIN_COUNTER, count + 1);
		}

		if (!updates.isEmpty())
			webClient.updateCore(CoreAPIConstants.CUSTOMER_PROFILE + customerProfile.getCustomerProfileId(), updates);
	}

	private void updateProfileCounter(CustomerProfile customerProfile, OperationType operationType,
			Map<String, Object> updates) {

		if (OperationType.RESET_PASSCODE.equals(operationType)) {
			Integer count = Optional.ofNullable(customerProfile.getPasscodeChangeCounter()).orElse(0);
			updates.put(PASSCODE_CHANGE_COUNTER, count + 1);
		} else if (OperationType.DEVICE_CHANGE.equals(operationType)) {
			Integer count = Optional.ofNullable(customerProfile.getDeviceChangeCounter()).orElse(0);
			updates.put(DEVICE_CHANGE_COUNTER, count + 1);
		} else if (OperationType.FORGOT_PASSCODE.equals(operationType)) {
			Integer count = Optional.ofNullable(customerProfile.getForgotPasscodeCounter()).orElse(0);
			updates.put(FORGOT_PASSCODE_COUNTER, count + 1);
		} else if (OperationType.ONLINE_VERIFICATION.equals(operationType)) {
			Integer count = Optional.ofNullable(customerProfile.getOnlineVerificationCounter()).orElse(0);
			updates.put(ONLINE_VERIFICATION_COUNTER, count + 1);
		} else if (OperationType.KYC_UPDATE.equals(operationType)) {
			Integer count = Optional.ofNullable(customerProfile.getKycUpdateCounter()).orElse(0);
			updates.put(KYC_UPDATE_COUNTER, count + 1);
		}

	}

}
