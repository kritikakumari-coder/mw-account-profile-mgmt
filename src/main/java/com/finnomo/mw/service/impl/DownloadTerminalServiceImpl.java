/**
 * 
 */
package com.finnomo.mw.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
import com.finnomo.mw.service.PdfGenerator;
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
	
	@Qualifier(value = ApplicationConstants.DOWNLOAD_TERMINAL+"pdf")
	@Autowired
	PdfGenerator<TerminalDTO> pdfGenerator;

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
			log.info("Fetching terminal details for requestId : {}, org id : {}, and email : {}", requestId, customerId,
					fetchDto.getEmailId());
			List<String> arr = new ArrayList<>();
			arr.add("888000888");
			fetchDto.setStoreId(arr);
			fetchDto.setOrganizationId("750246010");
			ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.TERMINAL,
					pageable);
			OrganizationFetchMasterDataObject obj = (OrganizationFetchMasterDataObject) responseDto.getData();

			terminalDetailList = obj != null ? (List<TerminalDTO>) obj.getTerminal() : new ArrayList<>();
			if (terminalDetailList == null) {
				terminalDetailList = new ArrayList<>();
			}
			String csvString = terminalCsvService.convertJsonToCSV(terminalDetailList);
			if (fetchDto.getFileType() == null)
				fetchDto.setFileType(FileType.PDF);
			if (FileType.CSV.equals(fetchDto.getFileType())) {
				executeCsvRequest(csvString, response, "terminal.csv");
			} else if (FileType.PDF.equals(fetchDto.getFileType())) {
				pdfGenerator.generatePdf(terminalDetailList, response.getOutputStream());
				executePdfRequest(csvString, response, "terminal.pdf");
			}

		} catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getLocalizedMessage());
		}

	}

}
