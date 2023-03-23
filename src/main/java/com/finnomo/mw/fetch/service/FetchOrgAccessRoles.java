/**
 * 
 */
package com.finnomo.mw.fetch.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrgAccessRoles;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.repo.RolesAccessMappingRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class FetchOrgAccessRoles implements FetchUserService {

	@Autowired
	RolesAccessMappingRepository rolesAccessMappingRepository;
	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData) {

		Long requestId = null;
		String agentType = null;
		String customerId = null;
		String api = APIConstants.ACCESS_ROLES;
		try {
			requestId = Utility.getRequestId(request);
			agentType = Utility.getAgentType(request);
			customerId = Utility.getCustomerIdFromRequest(request);
			UserSubType userSubType = Utility.getUserSubType(request);
			OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
					.getOrganizationMasterDataObject(masterData);

			if (StringUtils.isBlank(agentType) || userSubType == null) {
				log.info(ApplicationConstants.LOG_PREFIX, " No agentType available {}:", api, requestId, customerId,
						agentType);
				return;
			}

			List<String> roleList = rolesAccessMappingRepository.findAllByMerchantSubTypeAndOrgSubType(agentType,
					String.valueOf(userSubType));
			log.info("RequestId :{} , Role List : {} ", requestId, roleList.size());
			if (roleList.isEmpty())
				return;

			log.info("RequestId:{} , Fetch Role List, Response :{} ", requestId, roleList.size());
			orgMasterDataObject.setOrgAccessRoles(
					OrgAccessRoles.builder().roleList(roleList).build());

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + ", Fetch role list encountered errors: {}", api, requestId,
					customerId, e.getMessage());
		}
	}

}
