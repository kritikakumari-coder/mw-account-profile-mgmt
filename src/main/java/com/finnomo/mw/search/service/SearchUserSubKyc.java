package com.finnomo.mw.search.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.SubKyc;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.SubKycRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class SearchUserSubKyc implements SearchUserService {

	@Autowired
	private SubKycRepository subKycRepository;
	@Autowired
	private CustomerKycRepository customerKycRepository;
	
	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		CustomerKyc kyc = getKyc(profile, masterData);

		if (kyc == null)
			kyc = customerKycRepository.findFirstByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());

		if (kyc == null) {
			log.info("No KYC found found for customerId: {}", profile.getCustomerId());
			return;
		}
		List<SubKyc> subKycs = subKycRepository.findAllByCustomerKycId(kyc.getKycDetailsId());
		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		organizationSearchMasterDataObject.setOrgSubKYCList(subKycs);
		log.info("subKyc setted for customerId: ", profile.getCustomerId());
	}
	private CustomerKyc getKyc(CustomerProfile profile, SearchMasterDataObject masterData) {
		if (UserType.ORGANIZATION.equals(profile.getUserType())) {
			OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
					.getOrganizationMasterDataObject(masterData);
			return organizationSearchMasterDataObject.getOrgKyc();
		} else {
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);
			return customerSearchMasterDataObject.getCustomerKyc();
		}
	}

}
