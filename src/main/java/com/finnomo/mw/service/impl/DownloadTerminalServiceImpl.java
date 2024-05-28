/**
 * 
 */
package com.finnomo.mw.service.impl;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.DateUtility;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TerminalDTO;
import com.finnomo.mw.enums.FileType;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.service.DownloadService;
import com.finnomo.mw.service.FetchService;
import com.finnomo.mw.service.TerminalCsvService;
import com.finnomo.mw.util.One97PayWalletWebEncription;
import com.finnomo.mw.util.Utility;
import com.google.gson.Gson;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Slf4j
@Service(value = ApplicationConstants.DOWNLOAD_TERMINAL)
public class DownloadTerminalServiceImpl implements DownloadService {

	@Autowired
	FetchService fetchService;

	@Autowired
	TerminalCsvService terminalCsvService;

	@Autowired
	OrganizationDetailsRepository organizationDetailsRepository;

	@Override
	public void download(HttpServletRequest request, String encryptedString, HttpServletResponse response,
			Pageable pageable) {
		Long requestId = Utility.getRequestId(request);
		List<TerminalDTO> terminalDetailList;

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
			String organizationName = "ALL";
			if(StringUtils.isNotEmpty(customerId)){
				OrganizationDetails organizationDetails = organizationDetailsRepository.findByOrgId(Long.valueOf(customerId));
				organizationName = ObjectUtils.isNotEmpty(organizationDetails) ? organizationDetails.getTradeName() : "ALL";
			}

			log.info("Fetching terminal details for requestId : {}, org id : {}, and email : {}", requestId, customerId,
					fetchDto.getEmailId());
			ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.TERMINAL,
					pageable);
			OrganizationFetchMasterDataObject obj = (OrganizationFetchMasterDataObject) responseDto.getData();

			terminalDetailList = obj != null ? (List<TerminalDTO>) obj.getTerminal() : new ArrayList<>();
			if (terminalDetailList == null) {
				terminalDetailList = new ArrayList<>();
			}
			String finalOrganizationName = organizationName;
			terminalDetailList.stream().forEach(terminal -> terminal.setParentOrganizationName(finalOrganizationName));
			String csvString = terminalCsvService.convertJsonToCSV(terminalDetailList);
			String fileName = getFileName(fetchDto.getFileType());
			if (fetchDto.getFileType() == null)
				fetchDto.setFileType(FileType.CSV);
			if(FileType.CSV.equals(fetchDto.getFileType())){
				executeCsvRequest(csvString, response, fileName);
			} else if(FileType.PDF.equals(fetchDto.getFileType())){
				executePdfRequest(csvString, response, fileName);
			}


		} catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getLocalizedMessage());
		}

	}

	public String getFileName(FileType fileType) {
		StringBuilder sb = new StringBuilder("VFQ_MM_TerminalReport_");
		String currentDate = DateUtility.getDateTimeFromPattern(new Date(System.currentTimeMillis()), DateUtility.YYYY_MM_DD_HH_MM_SS);
		sb.append(currentDate);
		if(FileType.CSV.equals(fileType)){
			sb.append(".csv");
		} else if(FileType.PDF.equals(fileType)){
			sb.append(".pdf");
		}
		return sb.toString();
	}

}
