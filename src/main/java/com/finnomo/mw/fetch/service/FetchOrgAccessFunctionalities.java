/**
 * 
 */
package com.finnomo.mw.fetch.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.repo.OrganizationDetailsRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class FetchOrgAccessFunctionalities implements FetchUserService {

	@Autowired
	private OrganizationDetailsRepository organizationDetailsRepo;

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData) {
		// THIS METHOD TO BE IMPLEMENTED AFTER RESRUCTURING OF TABLES AND TICKET_SERVICE
		// WILL CALL CORE API
		return;

	}

}
