package com.finnomo.mw.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.exception.OnboardException;
import com.finnomo.mw.model.JourneyCustomerIdMapping;
import com.finnomo.mw.model.JourneyCustomerIdMapping.JourneyStatus;
import com.finnomo.mw.repo.JourneyCustomerIdMappingRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class JourneyCodeUtility {

	@Autowired
	private JourneyCustomerIdMappingRepository journeyCustomerIdMappingRepository;

	public Long getCustomerIdFromJourneyCode(String journeyCode) {
		JourneyCustomerIdMapping journeyCustomerIdMapping = journeyCustomerIdMappingRepository
				.findByJourneyCode(journeyCode);
		ValidatorUtility.isNotNull(journeyCustomerIdMapping, ResponseCodeConstant.JOURNEY_CODE_INVALID);

		if (!JourneyStatus.ACTIVE.equals(journeyCustomerIdMapping.getStatus())) {
			log.info("JourneyCustomerIdMapping status is not Active: {} for journeyCode: {}",
					journeyCustomerIdMapping.getStatus(), journeyCode);
			throw new OnboardException(ResponseCodeConstant.JOURNEY_CODE_NOT_ACTIVE);
		}
		ValidatorUtility.isNotNull(journeyCustomerIdMapping.getCustomerId(), ResponseCodeConstant.NO_DATA_FOUND_CODE);

		return journeyCustomerIdMapping.getCustomerId();
	}

}
