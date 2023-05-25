/**
 * 
 */
package com.finnomo.mw.fetch.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.model.RolesAccessMapping;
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
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData,Pageable pageable) {

		Long requestId = null;
		String customerId = null;
		String api = APIConstants.ACCESS_ROLES;
		try {
			requestId = Utility.getRequestId(request);
			String agentType = fetchDto.getAgentType();
			customerId = fetchDto.getOrganizationId();
			UserSubType userSubType = fetchDto.getUserSubType();
			OrganizationFetchMasterDataObject orgMasterDataObject = FetchMasterDataObject
					.getOrganizationMasterDataObject(masterData);

			if (StringUtils.isBlank(agentType) || userSubType == null) {
				log.info(ApplicationConstants.LOG_PREFIX, " No agentType available {}:", api, requestId, customerId,
						agentType);
				return;
			}

			List<RolesAccessMapping> roleList = rolesAccessMappingRepository
					.findAllByMerchantSubTypeAndOrgSubType(agentType, String.valueOf(userSubType));
			log.info("RequestId :{} , Role List : {} ", requestId, roleList.size());
			if (roleList.isEmpty())
				return;

			log.info("RequestId:{} , Fetch Role List, Response :{} ", requestId, roleList.size());
			orgMasterDataObject.setRoleList(roleList.stream().map(RolesAccessMapping::getRoles).collect(Collectors.toList()));

		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + ", Fetch role list encountered errors: {}", api, requestId,
					customerId, e.getMessage());
		}
	}

}
