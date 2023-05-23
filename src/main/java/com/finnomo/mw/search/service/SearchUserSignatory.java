package com.finnomo.mw.search.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchAgentResponseDto;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.Agent.SignatoryUserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.repo.AddressRepository;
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
	
	@Autowired
	private AddressRepository addressRepository;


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
			for (Agent agent : signatories) {
				SearchAgentResponseDto currAgent = getSearchAgentResponseDto(agent);
				List<Address> address = addressRepository.findFirstByAgentIdAndUserType(agent.getId(),
						AddressUserType.SIGNATORY);	
				if (CollectionUtils.isNotEmpty(address)) {
					List<CustomerAddressDTO> modifiedAddress = buildCustomerAddress(address);
					setSignatoryAddress(modifiedAddress,currAgent);
				}
				searchAgentResponseDtos.add(currAgent);
			}
				
			organizationSearchMasterDataObject.setSignatories(searchAgentResponseDtos);
		}

		Agent powerOfAttorney = agentRepository.findFirstByOrganisationIdAndSignatoryUserType(
				String.valueOf(profile.getCustomerId()), SignatoryUserType.POWER_OF_ATTORNEY);

		log.info("powerOfAttorney fetched for customerId: {}", profile.getCustomerId());
		if (powerOfAttorney != null) {
			log.info("powerOfAttorney is not null for customerID: {}", profile.getCustomerId());
			SearchAgentResponseDto currAgent = getSearchAgentResponseDto(powerOfAttorney);
			List<Address> address = addressRepository.findFirstByAgentIdAndUserType(powerOfAttorney.getId(),
					AddressUserType.POWER_OF_ATTORNEY);	
			if (CollectionUtils.isNotEmpty(address)) {
				List<CustomerAddressDTO> modifiedAddress = buildCustomerAddress(address);
				setSignatoryAddress(modifiedAddress,currAgent);
			}
			organizationSearchMasterDataObject.setPowerOfAttorney(currAgent);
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
	private void setSignatoryAddress(List<CustomerAddressDTO> customerAddress,
			SearchAgentResponseDto currAgent) {
		for (CustomerAddressDTO address : customerAddress) {
			if (address.getCustomerAddressType().equals(AddressTypeEnum.PRIMARY))
				currAgent.setPermanentAddress(address);
			else
				currAgent.setCurrentAddress(address);
		}
	}
	public List<CustomerAddressDTO> buildCustomerAddress(List<Address> addresses) {
		log.info("Updating address for agents");
		List<CustomerAddressDTO> response = new ArrayList<>();
		for(Address address :addresses) {
			response.add(CustomerAddressDTO.builder().country(address.getCountry()).customerAddressType(address.getAddressType())
				.customerBuildingName(address.getHouseNo()).customerCity(address.getCity())
				.customerPinCode(address.getPinCode()).customerStreet(address.getStreetNumber())
				.unitNumber(address.getUnitNumber()).zoneNumber(address.getZoneNumber()).build());
		}

		return response;

	}


}
