/**
 * 
 */
package com.finnomo.mw.fetch.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.hibernate.annotations.CreationTimestamp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.RegulatoryRequest;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.RegulatoryRequestRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */

@Service
@Slf4j
public class FetchUserAmlRfi implements FetchUserService {
	
	@Autowired
	RegulatoryRequestRepository regulatoryRequestRepo;
	
	@Autowired
	CustomerProfileRepository profileRepo;
	
	@Autowired
	CustomerKycRepository customerKycRepository;

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData,Pageable pageable) {
		final String api = APIConstants.AML_RFI;
		try {
			final Long requestId = Utility.getRequestId(request);
			log.info(ApplicationConstants.LOG_PREFIX + " getAmlRfiCases, DTO:{}", api, requestId, null, fetchDto);

			List<CustomerProfile> profileList = new ArrayList<>();
			List<RegulatoryRequest> regulatoryRequest = regulatoryRequestRepo.findAllByRfiFlag(Boolean.TRUE);
			log.info(ApplicationConstants.LOG_PREFIX + " RequestId :{}, regulatoryRequest List size : {} ", requestId,
					regulatoryRequest.size());

	        Map<Long, RegulatoryRequest> latestEntries = regulatoryRequest.stream()
	                .collect(Collectors.toMap(
	                		RegulatoryRequest::getCustomerId,
	                        entry -> entry,
	                        (existing, replacement) -> existing.getCreationTimestamp().after(replacement.getCreationTimestamp()) ? existing : replacement
	                ));

	        regulatoryRequest = new ArrayList<>(latestEntries.values());
			updateProfileList(regulatoryRequest, fetchDto, profileList);
			
			log.info("profile list size : {}",profileList.size());
			if (profileList.isEmpty()) {
				masterData.setAmlRfiResponseList(null);
				return;
			}

			profileList = profileList
					.stream().filter(x -> x != null && nationalityCheckForRfiDetails(requestId,
							x.getCustomerNationality(), fetchDto.getNationality(), APIConstants.AML_RFI))
					.collect(Collectors.toList());

			List<CustomerKyc> kycMappping = null;
			if (fetchDto.getUserType() != null)
				kycMappping = Optional.ofNullable(customerKycRepository.findAllByUserType(fetchDto.getUserType()))
						.orElse(Collections.emptyList());
			else
				kycMappping = Optional.ofNullable(customerKycRepository.findAll()).orElse(Collections.emptyList());
			Map<Long, CustomerKyc> kycMap = kycMappping.stream()
					.collect(Collectors.toMap(CustomerKyc::getCustomerId, customerKyc -> customerKyc, (x1, x2) -> x2));

			log.info(ApplicationConstants.LOG_PREFIX + " getAmlRfiCases Completed, DTO:{}", api, requestId, null);
			masterData.setAmlRfiResponseList(prepareAmlRfiResponse(profileList, kycMap)); 
			

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + "Error getAmlRfiCases : {}", api, Utility.getRequestId(request),
					null, e.getMessage());
		}

	}
	
	private void updateProfileList(List<RegulatoryRequest> regulatoryRequest, FetchDto fetchDto, List<CustomerProfile> profileList) {
		if (!regulatoryRequest.isEmpty()) {
			for (RegulatoryRequest requestDetails : regulatoryRequest) {
				CustomerProfile profile = Optional
						.ofNullable(profileRepo.findByCustomerId(requestDetails.getCustomerId()))
						.orElse(null);
				if (profile != null) {
					if (UserType.ORGANIZATION.equals(fetchDto.getUserType())) {
						if (UserType.ORGANIZATION.equals(profile.getUserType()))
							profileList.add(profile);
					} else if (UserType.CUSTOMER.equals(fetchDto.getUserType())) {
						if (UserType.CUSTOMER.equals(profile.getUserType()))
							profileList.add(profile);
					} else
						profileList.add(profile);
				}
			}
		}
		
	}

	private boolean nationalityCheckForRfiDetails(Long requestId, String profileNationality, String requestNationality,
			String api) {

		if (!("ALL".equalsIgnoreCase(requestNationality))
			&& (requestNationality != null && ((ApplicationConstants.NON_QATARI.equalsIgnoreCase(requestNationality)
					&& isCustomerQATARI(profileNationality))
					|| (!ApplicationConstants.NON_QATARI.equalsIgnoreCase(requestNationality)
							&& !requestNationality.equalsIgnoreCase(profileNationality))))) {
				log.info(ApplicationConstants.LOG_PREFIX + ", MISMATCH NATIONALITY, REQUEST:{} , CUSTOMER :{}", api,
						requestId, null, requestNationality, profileNationality);
				return false;
		}

		return true;
	}

}
