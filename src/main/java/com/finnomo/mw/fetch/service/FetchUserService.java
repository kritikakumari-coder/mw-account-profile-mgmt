package com.finnomo.mw.fetch.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.dto.AmlRfiResponseDataDTO;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerWallet;

public interface FetchUserService {

	void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData);
	
	default boolean isCustomerQATARI(String customerTxnCountryName) {
		return ("QATAR".equalsIgnoreCase(customerTxnCountryName) 
				|| "QATARI".equalsIgnoreCase(customerTxnCountryName));

	}
	
	default List<AmlRfiResponseDataDTO> prepareAmlRfiResponse(List<CustomerProfile> profileList,
			Map<Long, CustomerKyc> kycStatusMap) {
		List<AmlRfiResponseDataDTO> amlRfiList = new ArrayList<>();
		for (CustomerProfile profile : profileList) {
			AmlRfiResponseDataDTO amlRfi = AmlRfiResponseDataDTO.builder()
					.accountStatus(profile.getIsEnabled())
					.amlStatus(profile.getAmlResponseStatus())
					.firstName(profile.getFirstName())
					.middleName(profile.getMiddelName())
					.lastName(profile.getLastName())
					.lastName(profile.getLastName())
					.mobile(profile.getMobile()).build();
				
			CustomerKyc kyc = kycStatusMap.getOrDefault(profile.getCustomerId(), null);
			if (kyc != null) {
				amlRfi.setKycStatus(kyc.getKycStatus());
				amlRfi.setKycType(kyc.getKycType());
			}
			amlRfiList.add(amlRfi);
		}
		return amlRfiList;
	}

	default Object fetch(HttpServletRequest request, CustomerProfile customerProfile) {
		return null;
	}

}
