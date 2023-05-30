package com.finnomo.mw.fetch.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UpdatedOrgDetailsResponseDTO;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Service
@Slf4j
public class FetchUpdatedOrgDtls implements FetchUserService {
	
	@Autowired
	private OrganisationUpdateService organisationUpdateService;

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData,Pageable pageable) {
		OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		
		ResponseDTO responseDTO=organisationUpdateService.viewOrgUpdatedDetails(request, fetchDto, APIConstants.UPDATED_ORG_DETAILS);
		orgMasterDataObject.setUpdatedOrgDetails((UpdatedOrgDetailsResponseDTO)responseDTO.getData());
		log.info("UpdatedOrgDetails set");
	}

}
