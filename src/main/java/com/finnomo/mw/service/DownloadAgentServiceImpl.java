/**
 * 
 */
package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.util.One97PayWalletWebEncription;
import com.finnomo.mw.util.Utility;
import com.google.gson.Gson;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Slf4j
@Component
public class DownloadAgentServiceImpl {

	@Autowired
	private FetchService fetchService;

	@Autowired
	AgentDetailCsvService agentDetailCsvService;

	public void downloadAgents(HttpServletRequest request, String encryptedString, HttpServletResponse response,
			Pageable pageable) {
		Long requestId = Utility.getRequestId(request);
		List<AgentDetail> agentDetailList;

		try {
			log.info("Encrypted value receieved>>>> : {}", encryptedString);
			encryptedString = encryptedString.replace(" ", "+");
			String jsonString = One97PayWalletWebEncription.decrypt(encryptedString);
			log.info("Value after web request decryption>>>> : {}", jsonString);
			if (null == jsonString) {
				log.info("Error In decryption>>>> : {}", encryptedString);
			}
			FetchDto fetchDto = new Gson().fromJson(jsonString, FetchDto.class);
			fetchDto.setUserType(UserType.ORGANIZATION);
			log.info("DTO values after json map>>>> : {}", fetchDto);
			requestId = Utility.getRequestId(request);
			fetchDto.setOrganizationId("19");
			String customerId = fetchDto.getOrganizationId();
			log.info("Fetching agent details for requestId : {}, org id : {}, and email : {}", requestId, customerId,
					fetchDto.getEmailId());
			ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.ORG_AGENT,
					pageable);
			FetchMasterDataObject obj = (FetchMasterDataObject) responseDto.getData();
			agentDetailList = obj != null ? (List<AgentDetail>) obj.getAgentDetail() : new ArrayList<>();
			String csvString = agentDetailCsvService.convertJsonToCSV(agentDetailList);
			executePostRequest(csvString, response);
		} catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getLocalizedMessage());
		}

	}

	private void executePostRequest(String csvString, HttpServletResponse responseObject) {

		try {
			responseObject.setContentType("text/csv");
			responseObject.setHeader("Content-Disposition", "attachment; filename=agents.csv");
			responseObject.setHeader("Access-Control-Allow-Headers", "*");
			responseObject.setHeader("Access-Control-Expose-Headers",
					"Access-Control-Allow-Origin, Vary, Set-Cookie, Content-Type, Transfer-Encoding, Connection, Content-Disposition");
			responseObject.getWriter().write(csvString);

		} catch (Exception e) {
			log.error(ApplicationConstants.PREFIX_API_ERROR_LOGGER, e.getLocalizedMessage());
		}

	}

}
