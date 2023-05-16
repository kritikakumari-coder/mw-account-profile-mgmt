package com.finnomo.mw.search.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchAgentResponseDto;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.Agent.SignatoryUserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.repo.AgentRepository;
import com.finnomo.mw.repo.CustomerRFIFieldsRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class SearchUserSignatory implements SearchUserService {

	@Autowired
	private AgentRepository agentRepository;

	@Autowired
	private CustomerRFIFieldsRepository customerRFIFieldsRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {

		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		log.info("searching signatories for customerId: {}", profile.getCustomerId());

		List<Agent> signatories = agentRepository.findAllByOrganisationIdAndSignatoryUserType(
				String.valueOf(profile.getCustomerId()), SignatoryUserType.SIGNATORY);

		log.info("signatories fetched for customerId: {}", profile.getCustomerId());
		if (CollectionUtils.isNotEmpty(signatories)) {
			log.info("signatories is not empty for customerID: {}", profile.getCustomerId());
			List<SearchAgentResponseDto> searchAgentResponseDtos = new ArrayList<>();
			for (Agent agent : signatories)
				searchAgentResponseDtos.add(getSearchAgentResponseDto(agent));
			organizationSearchMasterDataObject.setSignatories(searchAgentResponseDtos);
		}

		Agent powerOfAttorney = agentRepository.findFirstByOrganisationIdAndSignatoryUserType(
				String.valueOf(profile.getCustomerId()), SignatoryUserType.POWER_OF_ATTORNEY);

		log.info("powerOfAttorney fetched for customerId: {}", profile.getCustomerId());
		if (powerOfAttorney != null) {
			log.info("powerOfAttorney is not null for customerID: {}", profile.getCustomerId());
			organizationSearchMasterDataObject.setPowerOfAttorney(getSearchAgentResponseDto(powerOfAttorney));
		}

		log.info("signatories setted for customerId: {}", profile.getCustomerId());
	}

	private SearchAgentResponseDto getSearchAgentResponseDto(Agent agent) {
		SearchAgentResponseDto searchAgentResponseDto = new SearchAgentResponseDto(Boolean.FALSE);
		BeanUtils.copyProperties(agent, searchAgentResponseDto);

		List<CustomerRFIFields> nullFields = customerRFIFieldsRepository
				.findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(agent.getId(), true);
		if (CollectionUtils.isNotEmpty(nullFields)) {
			searchAgentResponseDto.setFields(
					nullFields.stream().map(CustomerRFIFields::getRfiFieldName).collect(Collectors.toList()));
			searchAgentResponseDto.setIsRfiRequired(Boolean.TRUE);
		}

		return searchAgentResponseDto;
	}

}
