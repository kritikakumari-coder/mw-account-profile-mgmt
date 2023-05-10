package com.finnomo.mw.search.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.ImageDTO;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.ImageType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.ImageRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserOrganizationDetails implements SearchUserService {

	@Autowired
	private OrganizationDetailsRepository organisationDetailsRepository;

	@Autowired
	ImageRepository imageRepository;


	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		OrganizationDetails organisationDetails = organisationDetailsRepository.findByOrgId(profile.getCustomerId());
		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		ImageDTO img = imageRepository.findFirstByCustomerIdAndImageType(profile.getCustomerId(),
				ImageType.MERCHANT_REGISTRATION_FORM);
		if (img != null)
			organisationDetails.setMerchantFormImageId(img.getImageId());
		ImageDTO profileImg = imageRepository.findFirstByCustomerIdAndImageType(profile.getCustomerId(),
				ImageType.PROFILE_IMG);
		if(profileImg!=null)
			organisationDetails.setProfileImageId(profileImg.getImageId());
		organisationDetails.setLatitude(profile.getLatitude());
		organisationDetails.setLongitude(profile.getLongitude());
		organizationSearchMasterDataObject.setOrganisationDetails(organisationDetails);
		log.info("Org Details setted for customerId: ", profile.getCustomerId());
	}

}
