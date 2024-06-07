package com.finnomo.mw.search.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.OrganizationAdditionalFieldsDTO;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchAgentResponseDto;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.dto.SearchOrganizationDetailDto;
import com.finnomo.mw.dto.SearchRFIResponseDto;
import com.finnomo.mw.model.Agent;
import com.finnomo.mw.model.Agent.SignatoryUserType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.AgentRepository;
import com.finnomo.mw.repo.CustomerRFIFieldsRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserOrgAdditionalFields implements SearchUserService {

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepository;

	@Autowired
	private CustomerRFIFieldsRepository customerRFIFieldsRepository;

	@Autowired
	private AgentRepository agentRepository;

	@Autowired
	private SearchUserRFI searchUserRFI;

	@Autowired
	private AgentDetailRepository agentDetailRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		log.info("searching org additional fields for customerId: {}", profile.getCustomerId());

		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);

		OrganizationAdditionalFieldsDTO organizationAdditionalFieldsDTO = OrganizationAdditionalFieldsDTO.builder()
				.orgRfiRequired(Boolean.FALSE).signatoryRfiRequired(Boolean.FALSE)
				.isNotificationEnabled(profile.getIsNotificationEnabled()).build();
		Long customerId = profile.getCustomerId();

		organizationAdditionalFieldsDTO.setIsBiometricPopUp(profile.getIsBiometricPopUp());
		if (organizationSearchMasterDataObject.getOrgDetails() != null) {
//			this block means that user is hitting search/organization API, So no extra core call
			log.info("org details are already fetched for customerId: {}", customerId);
			SearchOrganizationDetailDto orgDetails = organizationSearchMasterDataObject.getOrgDetails();
			log.info("setting org CR expiry, for customerId: {}", customerId);
			organizationAdditionalFieldsDTO.setCrNo(orgDetails.getCrNo());
			organizationAdditionalFieldsDTO.setCrExpiry(orgDetails.getCrExpiry());
			organizationAdditionalFieldsDTO.setOrgName(orgDetails.getTradeName());
			SearchRFIResponseDto rfiDetails = organizationSearchMasterDataObject.getRfiDetails();
			if (rfiDetails != null) {
				log.info("setting org rfi required fields for customerId: {}", customerId);
				organizationAdditionalFieldsDTO.setOrgRfiRequired(rfiDetails.getIsRfiRequired());
				organizationAdditionalFieldsDTO.setOrgRfiMessage(rfiDetails.getRfiMessage());
			}

			List<SearchAgentResponseDto> signatories = organizationSearchMasterDataObject.getSignatories();
			if (CollectionUtils.isNotEmpty(signatories)) {
				for (SearchAgentResponseDto signatory : signatories) {
					if (signatory.getRfiDetails() != null
							&& Boolean.TRUE.equals(signatory.getRfiDetails().getIsRfiRequired())) {
						log.info("setting signatory rfi details as true for customerId: {}, signatoryId: {}",
								customerId, signatory.getId());
						organizationAdditionalFieldsDTO.setSignatoryRfiRequired(Boolean.TRUE);
						break;
					}
				}
			}
			AgentDetail agentDetail = organizationSearchMasterDataObject.getAgentDetail();
			if (agentDetail != null) {
				log.info("setting Admin Agent name for customerId: {}", customerId);
				organizationAdditionalFieldsDTO.setAdminAgentName(agentDetail.getAgentName());
			}

		} else {
//			this block means that user is hitting search/organization/additional-fields API
			OrganizationDetails orgDetails = organizationDetailsRepository.findByOrgId(customerId);
			ValidatorUtility.isNotNull(orgDetails, ResponseCodeConstant.NO_DATA_FOUND_CODE);
			log.info("org details are fetched for customerId: {}", customerId);
			organizationAdditionalFieldsDTO.setCrNo(orgDetails.getCrNo());
			organizationAdditionalFieldsDTO.setCrExpiry(orgDetails.getCrExpiry());
			organizationAdditionalFieldsDTO.setOrgName(orgDetails.getTradeName());

			List<CustomerRFIFields> rfiFields = customerRFIFieldsRepository
					.findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(customerId, true);
			if (CollectionUtils.isNotEmpty(rfiFields)) {
				log.info("setting org rfi required fields for customerId: {}", customerId);
				organizationAdditionalFieldsDTO.setOrgRfiRequired(true);
				organizationAdditionalFieldsDTO.setOrgRfiMessage(searchUserRFI.getMessage(request, profile,
						organizationSearchMasterDataObject,
						rfiFields.stream().map(CustomerRFIFields::getRfiFieldName).collect(Collectors.toList())));
			}

			List<Agent> signatories = agentRepository.findAllByOrganisationIdAndSignatoryUserType(
					String.valueOf(customerId), SignatoryUserType.SIGNATORY);
			if (CollectionUtils.isNotEmpty(signatories)) {
				for (Agent signatory : signatories) {
					List<CustomerRFIFields> signatoryRfiFields = customerRFIFieldsRepository
							.findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(signatory.getId(), true);
					if (CollectionUtils.isNotEmpty(signatoryRfiFields)) {
						log.info("setting signatory rfi details as true for customerId: {}, signatoryId: {}",
								customerId, signatory.getId());
						organizationAdditionalFieldsDTO.setSignatoryRfiRequired(Boolean.TRUE);
						break;
					}
				}
			}

			AgentDetail agentDetail = getAgentDetail(orgDetails);
			if (agentDetail != null)
				organizationAdditionalFieldsDTO.setAdminAgentName(agentDetail.getAgentName());
			//set organization mobile number
			organizationAdditionalFieldsDTO.setOrgMobile(profile.getMobile());
		}

		organizationSearchMasterDataObject.setOrgAdditionalFields(organizationAdditionalFieldsDTO);

	}
	private AgentDetail getAgentDetail(OrganizationDetails orgDetails) {
		AgentDetail agentDetail = null;
		if (orgDetails != null) {
			agentDetail = agentDetailRepository.findFirstByCustomerIdAndMobile(orgDetails.getOrgId(),
					orgDetails.getAgentMobileNumber());

		}
		if (agentDetail == null) {
			agentDetail = agentDetailRepository.findAdminAgent(orgDetails.getOrgId());

		}
		return agentDetail;

	}

}
