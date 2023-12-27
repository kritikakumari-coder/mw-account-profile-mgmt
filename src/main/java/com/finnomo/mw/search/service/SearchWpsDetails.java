package com.finnomo.mw.search.service;

import java.sql.Date;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.OrgWpsDetails;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.dto.WpsConsent;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.enums.WpsConsentStatus;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.repo.WpsConsentRepository;
import com.finnomo.mw.util.DateUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SearchWpsDetails implements SearchUserService {

	@Autowired
	OrganizationDetailsRepository organizationDetailsRepository;
	@Autowired
	WpsConsentRepository wpsConsentRepository;
	@Autowired
	CustomerProfileRepository customerProfileRepository;
	@Value("${wps.consent.request.tnc.uri}")
	private String tncUrl;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		// TODO Auto-generated method stub
		OrgWpsDetails wpsDetails = OrgWpsDetails.builder().build();
		log.info("fetching WPS Details");
		// MM-8702 fixed
		wpsDetails.setWpsUser(profile.getIsWpsEnabled());
		wpsDetails.setVirtualIban(profile.getVirtualIban());
		wpsDetails.setVirtualAccountNumber(profile.getVirtualActNumber());
		wpsDetails.setTermsAndConditionsPgUrl(tncUrl);
		if (profile.getUserType().equals(UserType.ORGANIZATION)) {
			OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			OrganizationDetails organisationDetails = organizationDetailsRepository
					.findByOrgId(profile.getCustomerId());
			if (organisationDetails != null) {
				wpsDetails.setWpsStatus(organisationDetails.getWpsStatus());
				if (organisationDetails.getWpsStatus() != null)
					wpsDetails.setResponseDescription(organisationDetails.getWpsStatus().getValue());

			}
			organizationSearchMasterDataObject.setWpsDetails(wpsDetails);
		} else {
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);
			WpsConsent wpsConsent = wpsConsentRepository.findFirstByCustomerId(profile.getCustomerId());
			if (wpsConsent != null) {
				wpsDetails.setEmployerId(wpsConsent.getEmployerOrgId());
				wpsDetails.setWpsConsentStatus(getWpsConsentStatus(wpsConsent.getStatus()));
				if (wpsConsent.getStatus() != null)
					wpsDetails.setResponseDescription(wpsConsent.getStatus().getValue());
				CustomerProfile organisationProfile = customerProfileRepository
						.findByCustomerId(wpsConsent.getEmployerOrgId());
				if (organisationProfile != null)
					wpsDetails.setEmployerName(organisationProfile.getFirstName());
				if(wpsConsent.getStatus() != null && WpsConsentStatus.ACCEPTED.equals(wpsConsent.getStatus()))
					wpsDetails.setWpsConsentDate(DateUtility.getLongFromSQLDate(wpsConsent.getLastUpdatedDateTime()));
			}
			customerSearchMasterDataObject.setWpsDetails(wpsDetails);
		}

	}
	
	private String getWpsConsentStatus(WpsConsentStatus status) {
		if(status==null) return null;
		if(WpsConsentStatus.ACCEPTED.equals(status)) return ApplicationConstants.CONSENTED;
		return status.name();
	}


}
