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
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.FileType;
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
@Service(value = ApplicationConstants.DOWNLOAD_AGENT)
public class DownloadAgentServiceImpl implements DownloadService {

	@Autowired
	private FetchService fetchService;

	@Autowired
	AgentDetailCsvService agentDetailCsvService;
	
	@Autowired
	AgentDetailDownloadService agentDetailDownloadService;

	@Override
	public void download(HttpServletRequest request, String encryptedString, HttpServletResponse response,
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
			String customerId = fetchDto.getOrganizationId();
			log.info("Fetching agent details for requestId : {}, org id : {}, and email : {}", requestId, customerId,
					fetchDto.getEmailId());
			ResponseDTO responseDto = agentDetailDownloadService.getAllAgentsReportList(request,fetchDto);
					
			FetchMasterDataObject obj = (FetchMasterDataObject) responseDto.getData();
			agentDetailList = obj != null ? (List<AgentDetail>) obj.getAgentDetail() : new ArrayList<>();
			String csvString = agentDetailCsvService.convertJsonToCSV(agentDetailList);
			if (fetchDto.getFileType() == null)
				fetchDto.setFileType(FileType.CSV);

			if (FileType.CSV.equals(fetchDto.getFileType())) {
				executeCsvRequest(csvString, response, "agents.csv");
			} else if (FileType.PDF.equals(fetchDto.getFileType())) {
				executePdfRequest(csvString, response, "agents.pdf");
			}
		} catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getLocalizedMessage());
		}

	}

}
