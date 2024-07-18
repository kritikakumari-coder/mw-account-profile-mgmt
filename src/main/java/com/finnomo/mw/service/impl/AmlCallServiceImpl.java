package com.finnomo.mw.service.impl;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.constants.ApplicationConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.AMLRequestDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.service.AmlCallService;
import com.finnomo.mw.service.AmlService;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AmlCallServiceImpl implements AmlCallService{
	
	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private AmlService amlService;
		
	@Override
	public void sendStatusChangeAmlNotification(HttpServletRequest request, Long requestId, Long customerId, String updatedStatus) {
		Long custId = Optional.ofNullable(customerId).orElse(Utility.getCustomerId(request));
		log.info("sendStatusChangeAmlNotification method call started for customerId : {}", custId);
		
		CustomerProfile profile = customerProfileRepository.findByCustomerId(customerId);
		log.info("AMLRequestDTO preparation started!");
		UserType userType = profile.getUserType();
		ActionType thirdPartyAction = null;
		if (UserType.CUSTOMER.equals(userType)) {
			thirdPartyAction = ActionType.CUSTOMERONBOARD;
		} else if (UserType.ORGANIZATION.equals(userType)) {
			thirdPartyAction = ActionType.ORGANIZATIONONBOARD;
		} else {
			return;
		}
		
		AMLRequestDTO amlRequestDTO = new AMLRequestDTO();
		amlRequestDTO.setRequestId(Optional.ofNullable(requestId).orElse(Utility.getRequestId(request)));
		amlRequestDTO.setChannel(Utility.getChannel(request));
		amlRequestDTO.setCustomerId(Optional.ofNullable(customerId).orElse(Utility.getCustomerId(request)));
		amlRequestDTO.setThirdPartyAction(thirdPartyAction);
		if(!ApplicationConstants.SIGNATORY_SHAREHOLDER_ADDITION.equals(updatedStatus)){
			amlRequestDTO.setStatus(updatedStatus);
			amlRequestDTO.setAmlStatusUpdateCheck(true);
		}

		log.info("AMLRequestDTO object sending to producer! , with request dto : {}",amlRequestDTO);
		amlService.sendAmlRequest(amlRequestDTO);
	}
}
