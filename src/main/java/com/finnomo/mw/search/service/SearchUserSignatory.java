package com.finnomo.mw.search.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.CustomerAddressDTO;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchAgentResponseDto;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.dto.SearchRFIResponseDto;
import com.finnomo.mw.enums.AddressUserType;
import com.finnomo.mw.enums.LanguagesEnum;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.Agent.SignatoryUserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields.RFIField;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.AgentRepository;
import com.finnomo.mw.util.MessageService;
import com.finnomo.mw.util.Utility;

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
	private AddressRepository addressRepository;

	@Autowired
	private SearchRfiService searchRfiService;

	@Autowired
	private MessageService messageService;

	@Value("${brand.name}")
	private String brandName;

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
				SearchAgentResponseDto currAgent = getSearchAgentResponseDto(agent,profile);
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
			SearchAgentResponseDto currAgent = getSearchAgentResponseDto(powerOfAttorney,profile);
			List<Address> address = addressRepository.findFirstByAgentIdAndUserType(powerOfAttorney.getId(),
					AddressUserType.POWER_OF_ATTORNEY);	
			if (CollectionUtils.isNotEmpty(address)) {
				List<CustomerAddressDTO> modifiedAddress = buildCustomerAddress(address);
				setSignatoryAddress(modifiedAddress,currAgent);
			}
			organizationSearchMasterDataObject.setPowerOfAttorney(currAgent);
		}
		log.info("searching shareholders for customerId: {}", profile.getCustomerId());

		List<Agent> shareholders = agentRepository.findAllByOrganisationIdAndSignatoryUserType(
				String.valueOf(profile.getCustomerId()), SignatoryUserType.SHAREHOLDER);
		log.info("shareholders fetched for customerId: {}", profile.getCustomerId());
		if (CollectionUtils.isNotEmpty(shareholders)) {
			log.info("shareholders is not empty for customerID: {}", profile.getCustomerId());
			List<SearchAgentResponseDto> searchAgentResponseDtos = new ArrayList<>();
			for (Agent agent : shareholders) {
				SearchAgentResponseDto currAgent = getSearchAgentResponseDto(agent,profile);
				List<Address> address = addressRepository.findFirstByAgentIdAndUserType(agent.getId(),
						AddressUserType.SHAREHOLDER);	
				if (CollectionUtils.isNotEmpty(address)) {
					List<CustomerAddressDTO> modifiedAddress = buildCustomerAddress(address);
					setSignatoryAddress(modifiedAddress,currAgent);
				}
				searchAgentResponseDtos.add(currAgent);
			}
			organizationSearchMasterDataObject.setShareholders(searchAgentResponseDtos);
		}
		log.info("signatories setted for customerId: {}", profile.getCustomerId());
	}

	private SearchAgentResponseDto getSearchAgentResponseDto(Agent agent, CustomerProfile profile) {
		SearchAgentResponseDto searchAgentResponseDto = new SearchAgentResponseDto();
		BeanUtils.copyProperties(agent, searchAgentResponseDto);
		searchAgentResponseDto.setAuthSignId(agent.getId());
		SearchRFIResponseDto rfiDetails = searchRfiService.getRfiDetails(agent.getId());
		if (rfiDetails != null && CollectionUtils.isNotEmpty(rfiDetails.getFields())) {
			log.info("fields are not empty, so getting message");
			rfiDetails.setRfiMessage(getMessage(profile, rfiDetails.getFields(), agent));
		}
		searchAgentResponseDto.setRfiDetails(rfiDetails);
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
				.customerPinCode(address.getPinCode()).customerStreet(address.getStreetNumber()).customerTown(address.getCity())
				.unitNumber(address.getUnitNumber()).zoneNumber(address.getZoneNumber()).build());
		}

		return response;

	}


	private String getMessage(CustomerProfile profile, List<RFIField> fields, Agent agent) {
		StringBuilder sb = new StringBuilder();
		for (RFIField rfiField : fields) {
			sb.append(rfiField);
			sb.append(", ");
		}
		String appLang = Optional.ofNullable(profile.getAppLanguage()).orElse(LanguagesEnum.en.name());
		String title = messageService.getMessage(ResponseCodeConstant.RFI_AGENT_MESSAGE_TITLE,
				Utility.getLocale(appLang));
		String banner = messageService.getMessage(
				ResponseCodeConstant.RFI_MESSAGE, new Object[] { agent.getIdType(), agent.getIdNumber(),
						profile.getMobile(), sb.substring(0, sb.length() - 2), brandName },
				Utility.getLocale(appLang));
		return title + ApplicationConstants.Delimiters.EQUALS_TO + banner;
	}

}
