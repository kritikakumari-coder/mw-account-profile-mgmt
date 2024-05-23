/**
 * 
 */
package com.finnomo.mw.service;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.TerminalDTO;
import com.opencsv.CSVWriter;
import com.opencsv.ICSVWriter;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class TerminalCsvService {
	
	private final String className = this.getClass().getSimpleName();

	public String convertJsonToCSV(List<TerminalDTO> terminalDetailList) {
		try {
			StringWriter stringWriter = new StringWriter();
			CSVWriter csvWriter = new CSVWriter(stringWriter, ICSVWriter.DEFAULT_SEPARATOR,
					ICSVWriter.NO_QUOTE_CHARACTER, ICSVWriter.DEFAULT_ESCAPE_CHARACTER, ICSVWriter.DEFAULT_LINE_END);

			log.info("writing headers class : {}",className);
			csvWriter.writeNext(getHeaders());
			log.info("headers added");

			log.info("writing terminal started");
			for (TerminalDTO terminal : terminalDetailList) {
				if (terminal != null) {
					csvWriter.writeNext(getValues(terminal));
				}

			}
			log.info("writing terminal completed");
			// Flush and close resources
			csvWriter.flush();
			csvWriter.close();

			// Return CSV as a string
			return stringWriter.toString();
		} catch (IOException e) {
			log.error(ApplicationConstants.PREFIX_API_ERROR_LOGGER, e.getLocalizedMessage());
		}
		return StringUtils.EMPTY;
	}

	private static String[] getHeaders() {
	    return new String[] {
	        // Add more headers here if needed
				"ORGANIZATION_ID", "ORGANIZATION_NAME", "STORE_ID", "STORE_NAME", "TERMINAL_ID", "TERMINAL_NAME",
				"STATUS", "ADDRESS", " LATITUDE", "LONGITUDE", "SSM_COORDINATES", "CREATED_DATE_TIME", "LAST_UPDATED_DATE_TIME",
				"CREATED_AGENT_NAME", "CREATED_AGENTID", "USER_NAME", "TERMINAL_CATEGORY", "POS_MODEL", "MSISDN", "SIM_NUMBER",
				"POS_DEVICE_ID", "REFUND", "IP_ADDRESS"
	    };

	}
	//"terminalId", "terminalName", "parentOrganizationId", "status", "ssmLatitude", "ssmLongitude",
	//	        "ssmAddress", "ssmCoordinates", "lastUpdatedDate", "createdDate", "createdAgentId", "createdAgentName",
	//	        "terminalCategory", "userName", "storeId", "notificationEnabled", "storeName", "isDeleted", "enableRefund",
	//	        "posModel", "simNumber", "posDeviceId", "msisdn", "customerPaymentPOS", "cashInPOS"
	// "ORGANIZATION_NAME", "REFUND",

	private static String[] getValues(TerminalDTO terminal) {
	    String terminalId = terminal.getTerminalId() != null ? String.valueOf(terminal.getTerminalId()) : "";
	    String terminalName = terminal.getTerminalName() != null ? terminal.getTerminalName() : "";
	    String parentOrganizationId = terminal.getParentOrganizationId() != null ? String.valueOf(terminal.getParentOrganizationId()) : "";
	    String status = terminal.getStatus() != null ? terminal.getStatus().toString() : "";
	    String ssmLatitude = terminal.getSsmLatitude() != null ? terminal.getSsmLatitude() : "";
	    String ssmLongitude = terminal.getSsmLongitude() != null ? terminal.getSsmLongitude() : "";
	    String ssmAddress = terminal.getSsmAddress() != null ? terminal.getSsmAddress() : "";
	    String ssmCoordinates = terminal.getSsmCoordinates() != null ? terminal.getSsmCoordinates() : "";
	    String lastUpdatedDate = terminal.getLastUpdatedDate() != null ? terminal.getLastUpdatedDate().toString() : "";
	    String createdDate = terminal.getCreatedDate() != null ? terminal.getCreatedDate().toString() : "";
	    String createdAgentId = terminal.getCreatedAgentId() != null ? terminal.getCreatedAgentId() : "";
	    String createdAgentName = terminal.getCreatedAgentName() != null ? terminal.getCreatedAgentName() : "";
	    String terminalCategory = terminal.getTerminalCategory() != null ? terminal.getTerminalCategory().toString() : "";
	    String userName = terminal.getUserName() != null ? terminal.getUserName() : "";
	    String storeId = terminal.getStoreId() != null ? String.valueOf(terminal.getStoreId()) : "";
	    String storeName = terminal.getStoreName() != null ? terminal.getStoreName() : "";
	    String enableRefund = terminal.getEnableRefund() != null ? terminal.getEnableRefund().toString() : "";
	    String posModel = terminal.getPosModel() != null ? terminal.getPosModel().toString() : "";
	    String simNumber = terminal.getSimNumber() != null ? terminal.getSimNumber() : "";
	    String posDeviceId = terminal.getPosDeviceId() != null ? terminal.getPosDeviceId() : "";
	    String msisdn = terminal.getMsisdn() != null ? terminal.getMsisdn() : "";
		String parentOrganizationName = terminal.getParentOrganizationName()!= null ? terminal.getParentOrganizationName() : "";
		String ipAddress = terminal.getIpAddress()!= null ? terminal.getIpAddress() : "";

	    return new String[] { parentOrganizationId, parentOrganizationName, storeId, storeName, terminalId, terminalName,
				status, ssmAddress, ssmLatitude, ssmLongitude, ssmCoordinates, createdDate, lastUpdatedDate, createdAgentName,
				createdAgentId, userName, terminalCategory, posModel, msisdn, simNumber, posDeviceId, enableRefund, ipAddress
	        // Add more values here if needed
	    };
	}


}
