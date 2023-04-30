/**
 * 
 */
package com.finnomo.mw.dto;

import java.sql.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author shiv1.pandey
 *
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchUserTicketDTO {

	/** The tech user id. */
	private Long techUserId;

	/** The customer id. */
	private Long customerId;

	/** The creation date from. */
	private Date creationDateFrom;

	/** The creation date to. */
	private Date creationDateTo;

	/** The ticket status. */
	private String ticketStatus;

	/** The ticket id or msisdn. */
	private String ticketIdOrMsisdn;

	/** The view type. */
	private String viewType;

	/** The nationality. */
	private String nationality;

	/** The language. */
	private String language;

	private String organisationRole;

	private String organisationMsisdn;

	private String organisationCode;

	private String ticketCategory;

	private String categoryType;

	private List<String> categoryTypes;

	private String orgVendor;

	private String msisdnType;

	private List<Long> ticketCategoryIds;
	
	private List<String> accessRightNames;

	/**
	 * @return the organisationCode
	 */
	public String getOrganisationCode() {
		return organisationCode;
	}

	/**
	 * @param organisationCode the organisationCode to set
	 */
	public void setOrganisationCode(String organisationCode) {
		this.organisationCode = organisationCode;
	}

	public String getTicketCategory() {
		return ticketCategory;
	}

	public void setTicketCategory(String ticketCategory) {
		this.ticketCategory = ticketCategory;
	}

	public List<Long> getTicketCategoryIds() {
		return ticketCategoryIds;
	}

	public void setTicketCategoryIds(List<Long> ticketCategoryIds) {
		this.ticketCategoryIds = ticketCategoryIds;
	}

	public String getCategoryType() {
		return categoryType;
	}

	public void setCategoryType(String categoryType) {
		this.categoryType = categoryType;
	}

	public List<String> getCategoryTypes() {
		return categoryTypes;
	}

	public void setCategoryTypes(List<String> categoryTypes) {
		this.categoryTypes = categoryTypes;
	}

	public String getOrgVendor() {
		return orgVendor;
	}

	public void setOrgVendor(String orgVendor) {
		this.orgVendor = orgVendor;
	}

	public List<String> getAccessRightNames() {
		return accessRightNames;
	}

	public void setAccessRightNames(List<String> accessRightNames) {
		this.accessRightNames = accessRightNames;
	}

	@Override
	public String toString() {
		return "SearchUserTicketDTO [techUserId=" + techUserId + ", customerId=" + customerId + ", creationDateFrom="
				+ creationDateFrom + ", creationDateTo=" + creationDateTo + ", ticketStatus=" + ticketStatus
				+ ", ticketIdOrMsisdn=" + ticketIdOrMsisdn + ", viewType=" + viewType + ", nationality=" + nationality
				+ ", language=" + language + ", organisationRole=" + organisationRole + ", organisationMsisdn="
				+ organisationMsisdn + ", organisationCode=" + organisationCode + ", ticketCategory=" + ticketCategory
				+ ", categoryType=" + categoryType + ", categoryTypes=" + categoryTypes + ", orgVendor=" + orgVendor
				+ ", msisdnType=" + msisdnType + ", ticketCategoryIds=" + ticketCategoryIds + ", accessRightNames="
				+ accessRightNames + "]";
	}
}
