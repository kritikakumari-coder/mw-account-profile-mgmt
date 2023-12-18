package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.AgentDetail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class FetchMasterDataObject {

	private Double balance;
	List<AmlRfiResponseDataDTO> amlRfiResponseList;
	private List<AgentDetail> agentDetail;

	public static FetchMasterDataObject getResponseMasterDataObject(UserType userType) {
		FetchMasterDataObject masterDataObject = null;
		switch (userType) {
		case CUSTOMER:
			masterDataObject = new CustomerFetchMasterDataObject();
			break;
		case ORGANIZATION:
			masterDataObject = new OrganizationFetchMasterDataObject();
			break;
		default:
			break;
		}
		return masterDataObject;
	}

	public static CustomerFetchMasterDataObject getCustomerMasterDataObject(
			FetchMasterDataObject fetchMasterDataObject) {
		return (CustomerFetchMasterDataObject) fetchMasterDataObject;
	}

	public static OrganizationFetchMasterDataObject getOrganizationMasterDataObject(
			FetchMasterDataObject fetchMasterDataObject) {
		return (OrganizationFetchMasterDataObject) fetchMasterDataObject;
	}

}
