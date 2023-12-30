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
import com.finnomo.mw.model.AgentDetail;
import com.opencsv.CSVWriter;
import com.opencsv.ICSVWriter;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class AgentDetailCsvService {

	private final String className = this.getClass().getSimpleName();

	public String convertJsonToCSV(List<AgentDetail> agentDetailList) {
		try {
			StringWriter stringWriter = new StringWriter();
			CSVWriter csvWriter = new CSVWriter(stringWriter, ICSVWriter.DEFAULT_SEPARATOR,
					ICSVWriter.NO_QUOTE_CHARACTER, ICSVWriter.DEFAULT_ESCAPE_CHARACTER, ICSVWriter.DEFAULT_LINE_END);

			log.info("writing headers");
			csvWriter.writeNext(getHeaders());
			log.info("headers added");

			log.info("writing agents started");
			for (AgentDetail agentDetail : agentDetailList) {
				if (agentDetail != null) {
					csvWriter.writeNext(getValues(agentDetail));
				}

			}
			log.info("writing agents comleted");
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
		// Replace with your column names
		return new String[] { "agentDetailId", "customerId", "storeId", "email", "mobile", "agentName", "agentCode",
				"agentLevel", "techUserId", "agentRole", "userSubType", "organizationId", "isDeleted", "additionalName",
				"createdBy", "createdOn", "agentStatus", "lastLogin", "storeName", "idType", "idNumber",
				"ecrAgentName" };
	}

	private static String[] getValues(AgentDetail agentDetail) {
		String agentDetailId = String.valueOf(agentDetail.getAgentDetailId());
		String customerId = String.valueOf(agentDetail.getCustomerId());
		String storeId = agentDetail.getStoreId() != null ? String.valueOf(agentDetail.getStoreId()) : "";
		String email = agentDetail.getEmail() != null ? agentDetail.getEmail() : "";
		String mobile = agentDetail.getMobile() != null ? agentDetail.getMobile() : "";
		String agentName = agentDetail.getAgentName() != null ? agentDetail.getAgentName() : "";
		String agentCode = agentDetail.getAgentCode() != null ? agentDetail.getAgentCode() : "";
		String agentLevel = agentDetail.getAgentLevel() != null ? agentDetail.getAgentLevel().name() : "";
		String techUserId = "";
		String agentRole = agentDetail.getAgentRole() != null ? agentDetail.getAgentRole() : "";
		String userSubType = agentDetail.getUserSubType() != null ? agentDetail.getUserSubType() : "";
		String organizationId = agentDetail.getOrganizationId() != null ? agentDetail.getOrganizationId() : "";
		String isDeleted = agentDetail.getIsDeleted() != null ? agentDetail.getIsDeleted().toString() : "";
		String additionalName = agentDetail.getAdditionalName() != null ? agentDetail.getAdditionalName() : "";
		String createdBy = agentDetail.getCreatedBy() != null ? agentDetail.getCreatedBy() : "";
		String createdOn = agentDetail.getCreatedOn() != null ? agentDetail.getCreatedOn().toString() : "";
		String agentStatus = agentDetail.getAgentStatus() != null ? agentDetail.getAgentStatus() : "";
		String lastLogin = agentDetail.getLastLogin() != null ? agentDetail.getLastLogin().toString() : "";
		String storeName = agentDetail.getStoreName() != null ? agentDetail.getStoreName() : "";
		String resetAttempt = agentDetail.getResetAttempt() != null ? String.valueOf(agentDetail.getResetAttempt())
				: "";
		String passwordLink = agentDetail.getPasswordLink() != null ? agentDetail.getPasswordLink() : "";
		String lastEmailSentTime = agentDetail.getLastEmailSentTime() != null
				? agentDetail.getLastEmailSentTime().toString()
				: "";
		String idType = agentDetail.getIdType() != null ? agentDetail.getIdType().toString() : "";
		String idNumber = agentDetail.getIdNumber() != null ? agentDetail.getIdNumber() : "";
		String ecrAgentName = agentDetail.getEcrAgentName() != null ? agentDetail.getEcrAgentName() : "";
		String updateTimestamp = agentDetail.getUpdateTimestamp() != null ? agentDetail.getUpdateTimestamp().toString()
				: "";

		return new String[] { agentDetailId, customerId, storeId, email, mobile, agentName, agentCode, agentLevel,
				techUserId, agentRole, userSubType, organizationId, isDeleted, additionalName, createdBy, createdOn,
				agentStatus, lastLogin, storeName, resetAttempt, passwordLink, lastEmailSentTime, idType, idNumber,
				ecrAgentName, updateTimestamp };
	}
}
