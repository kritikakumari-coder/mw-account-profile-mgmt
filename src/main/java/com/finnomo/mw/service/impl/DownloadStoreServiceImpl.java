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
import com.finnomo.mw.dto.Store;
import com.finnomo.mw.enums.FileType;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.service.DownloadService;
import com.finnomo.mw.service.FetchService;
import com.finnomo.mw.service.PdfGenerator;
import com.finnomo.mw.service.StoreCsvService;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Slf4j
@Service(value = ApplicationConstants.DOWNLOAD_STORE)
public class DownloadStoreServiceImpl implements DownloadService {

	@Autowired
	FetchService fetchService;

	@Autowired
	StoreCsvService storeCsvService;
	
	@Qualifier(value = ApplicationConstants.DOWNLOAD_STORE+"pdf")
	@Autowired
	PdfGenerator<Store> pdfGenerator;

	@Override
	public void download(HttpServletRequest request, String encryptedString, HttpServletResponse response,
			Pageable pageable) {
		Long requestId = Utility.getRequestId(request);
		List<Store> allStores;

		try {
//			log.info("Encrypted value receieved>>>> : {}", encryptedString);
//			encryptedString = encryptedString.replace(" ", "+");
//			String jsonString = One97PayWalletWebEncription.decrypt(encryptedString);
//			log.info("Value after web request decryption>>>> : {}", jsonString);
//			if (null == jsonString) {
//				log.info("Error In decryption>>>> : {}", encryptedString);
//			}
			FetchDto fetchDto = FetchDto.builder().organizationId("13332").build();
//					new Gson().fromJson(jsonString, FetchDto.class);
			fetchDto.setUserType(UserType.ORGANIZATION);
			log.info("DTO values after json map>>>> : {}", fetchDto);
			requestId = Utility.getRequestId(request);
			String customerId = fetchDto.getOrganizationId();
			log.info("Fetching store details for requestId : {}, org id : {}, and email : {}", requestId, customerId,
					fetchDto.getEmailId());
			ResponseDTO responseDto = fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.ORG_STORE,
					pageable);
			OrganizationFetchMasterDataObject obj = (OrganizationFetchMasterDataObject) responseDto.getData();

			allStores = obj != null ? (List<Store>) obj.getStoreList() : new ArrayList<>();
			if(allStores==null) {
				allStores = new ArrayList<>();
			}
			if (fetchDto.getFileType() == null)
				fetchDto.setFileType(FileType.PDF);
			if (FileType.CSV.equals(fetchDto.getFileType())) {
				String csvString = storeCsvService.convertJsonToCSV(allStores);
			    executeCsvRequest(csvString, response, "stores.csv");
			} else if (FileType.PDF.equals(fetchDto.getFileType())) {
				pdfGenerator.generatePdf(allStores, response.getOutputStream());
			    executePdfRequest("", response, "stores.pdf");
			}
			
			
		} catch (Exception e) {
			log.error(LoggerConstants.ERROR_OCCURED, e.getLocalizedMessage());
		}

	}

}
