/**
 * 
 */
package com.finnomo.mw.search.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import com.finnomo.mw.enums.ChargedOnType;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.OrganisationServiceChargeDTO;
import com.finnomo.mw.dto.OrganizationSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.OrgCommission;
import com.finnomo.mw.repo.OrgCommissionRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class SearchUserCommission implements SearchUserService {

	@Autowired
	OrgCommissionRepository orgCommissionRepository;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		Long customerId = profile.getCustomerId();
		List<OrgCommission> serviceCharge = orgCommissionRepository.findAllByOrgCode(String.valueOf(customerId));
		log.info("Searching org service charge/commision for orgid : {} started",customerId);
		List<OrganisationServiceChargeDTO> orgServiceCharge = new ArrayList<>();
		if (CollectionUtils.isNotEmpty(serviceCharge)) {
			orgServiceCharge = serviceCharge.stream()
					.map(x -> OrganisationServiceChargeDTO.builder().startRange(x.getSlabStart())
							.endRange(x.getSlabEnd()).vodafoneComm(x.getCommissionValue())
							.txnType(x.getTxnType())
							.commisionType(x.getCommissionType())
							.vodafoneCommFlat(x.getCommissionValueFlat())
							.commissionSource(x.getCommissionSource()).merchantCommissionValue(x.getMerchantCommissionValue()) 
							.merchantCommissionValueFlat(x.getMerchantCommissionValueFlat()).txnSubType(x.getTxnSubType())
							.chargedOn(x.getChargedOn()==null ? ChargedOnType.TRANSACTION_AMOUNT : x.getChargedOn()).build())
					.collect(Collectors.toList());
			
		}
		log.info("Searching org service charge/commission. Total records: {}", orgServiceCharge.size());
		for (OrganisationServiceChargeDTO dto : orgServiceCharge) {
		    log.info("Org Service Charge DTO: {}", dto);
		}
		
		OrganizationSearchMasterDataObject organizationSearchMasterDataObject = SearchMasterDataObject
				.getOrganizationMasterDataObject(masterData);
		log.info("Searching org service charge/commision for orgid : {} completed",customerId);
		organizationSearchMasterDataObject.setOrganisationServiceCharge(orgServiceCharge);

	}

}
