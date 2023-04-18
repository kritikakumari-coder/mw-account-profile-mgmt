/**
 * 
 */
package com.finnomo.mw.fetch.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.Agent.SignatoryUserType;
import com.finnomo.mw.repo.AgentRepository;
import com.finnomo.mw.util.JourneyCodeUtility;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class FetchOrgSignatory implements FetchUserService {

	@Autowired
	private AgentRepository agentRepository;

	@Autowired
	private JourneyCodeUtility journeyCodeUtility;

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData) {

		Long requestId = null;
		String customerId = null;
		String api = APIConstants.SIGNATORY;
		try {
			requestId = Utility.getRequestId(request);
			OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			if (!StringUtils.isBlank(fetchDto.getJourneyCode())) {
				Long id = journeyCodeUtility.getCustomerIdFromJourneyCode(fetchDto.getJourneyCode());
				if (id == null) {
					log.info("JourneyCode is invalid or not active");
					return;
				}
				customerId = String.valueOf(id);
			} else
				customerId = fetchDto.getOrganizationId();
			log.info("RequestId :{} , customerId : {} ", requestId, customerId);
			List<Agent> signatories = agentRepository.findAllByOrganisationIdAndSignatoryUserType(customerId,
					SignatoryUserType.SIGNATORY);
			orgMasterDataObject.setSignatories(signatories);

			Agent powerOfAttorney = agentRepository.findFirstByOrganisationIdAndSignatoryUserType(customerId,
					SignatoryUserType.POWER_OF_ATTORNEY);
			orgMasterDataObject.setPowerOfAttorney(powerOfAttorney);
			log.info("signatories fetched for customerId: :{} ", customerId);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + ", Fetch signatory list encountered errors: {}", api, requestId,
					customerId, e.getMessage());
		}

	}

}
