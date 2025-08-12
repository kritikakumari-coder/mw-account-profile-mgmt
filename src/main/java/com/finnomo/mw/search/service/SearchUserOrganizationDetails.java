package com.finnomo.mw.search.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ImageDTO;
import com.finnomo.mw.dto.OrgCC;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.dto.SearchOrganizationDetailDto;
import com.finnomo.mw.enums.ImageType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.ImageRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.ValidatorUtility;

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
		log.info("searching org Details for customerId: {}", profile.getCustomerId());
		OrganizationDetails organizationDetails = organisationDetailsRepository.findByOrgId(profile.getCustomerId());

		ValidatorUtility.isNotNull(organizationDetails, ResponseCodeConstant.NO_DATA_FOUND_CODE);

		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);

		SearchOrganizationDetailDto searchOrganizationDetailDto = new SearchOrganizationDetailDto();
		BeanUtils.copyProperties(organizationDetails, searchOrganizationDetailDto);
		searchOrganizationDetailDto.setIsAutoStoreClearance(organizationDetails.getAutoStoreClearance());

		log.info("searching MAF and profile image for customerId: {}", profile.getCustomerId());
		List<ImageDTO> images = imageRepository.findByCustomerIdAndImageTypeIn(profile.getCustomerId(),
				Arrays.asList(ImageType.MERCHANT_REGISTRATION_FORM, ImageType.PROFILE_IMG));

		for (ImageDTO image : images) {
			if (ImageType.MERCHANT_REGISTRATION_FORM.equals(image.getImageType()))
				searchOrganizationDetailDto.setMerchantFormImageId(image.getImageId());
			else if (ImageType.PROFILE_IMG.equals(image.getImageType()))
				searchOrganizationDetailDto.setProfileImageId(image.getImageId());
		}

		searchOrganizationDetailDto.setLatitude(profile.getLatitude());
		searchOrganizationDetailDto.setLongitude(profile.getLongitude());
		searchOrganizationDetailDto.setIsNotificationEnabled(profile.getIsNotificationEnabled());
		searchOrganizationDetailDto.setAppLanguage(profile.getAppLanguage());

		// ios app search org issue
		String channel = request.getHeader(ApplicationConstants.CHANNEL);
		String deviceType = request.getHeader(ApplicationConstants.DEVICE_TYPE);
		String appName = request.getHeader("appname");
		if ("APP".equalsIgnoreCase(channel) && "IOS".equalsIgnoreCase(deviceType)
				&& "iPayMerchant".equalsIgnoreCase(appName)) {
			searchOrganizationDetailDto.setCutoffBalance(null);

		}
		setOrgCCDetails(searchOrganizationDetailDto, profile.getCustomerId());
		organizationSearchMasterDataObject.setOrgDetails(searchOrganizationDetailDto);
		log.info("Org Details setted for customerId: {}", profile.getCustomerId());
	}

	private void setOrgCCDetails(SearchOrganizationDetailDto searchOrganizationDetailDto, Long customerId) {
		try {
			log.info("searching org CC Details for customerId: {}", customerId);
			OrgCC orgCCRequest = OrgCC.builder().orgId(customerId).build();
			List<OrgCC> orgCCs = organisationDetailsRepository.findOrgCCsByOrgId(orgCCRequest);
			if (orgCCs != null && !orgCCs.isEmpty()) {
				searchOrganizationDetailDto.setOrgCC(orgCCs);
				Optional<OrgCC> primaryCC = orgCCs.stream()
						.filter(orgCC -> Boolean.TRUE.equals(orgCC.getIsPrimary()))
						.findFirst();
				if (!primaryCC.isPresent()) {
					log.info("no primary cc found. setting cc details from first cc");
					searchOrganizationDetailDto.setCcEstablishmentNumber(orgCCs.get(0).getCcNo());
					if (orgCCs.get(0).getCcExpiry() != null) {
						searchOrganizationDetailDto.setCcExpiry(orgCCs.get(0).getCcExpiry());

					}
					return;
				}
				log.info("primary cc found : {}", primaryCC.get().getCcNo());
				searchOrganizationDetailDto.setCcEstablishmentNumber(primaryCC.get().getCcNo());
				if (primaryCC.get().getCcExpiry() != null) {
					searchOrganizationDetailDto.setCcExpiry(primaryCC.get().getCcExpiry());

				}
			}
		} catch (Exception e) {
			log.error("Error in setOrgCCDetails for customerId: {}", customerId, ExceptionUtils.getMessage(e));
		}
	}

}
