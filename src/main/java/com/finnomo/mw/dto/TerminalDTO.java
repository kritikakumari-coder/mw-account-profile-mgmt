package com.finnomo.mw.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import com.finnomo.mw.enums.Status;
import com.finnomo.mw.enums.TerminalCategory;
import com.finnomo.mw.model.TerminalDetails.POSModel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class TerminalDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
		
	private Long terminalId;
	private String terminalName;
	private Long parentOrganizationId;
	private Status status;
	private String ssmLatitude;
	private String ssmLongitude;
	private String ssmAddress;
	private String ssmCoordinates;
	private Timestamp lastUpdatedDate;
	private Timestamp createdDate;
	private String createdAgentId;
	private String createdAgentName;
	private TerminalCategory terminalCategory;
	private String userName;
	private Long storeId;
	private Boolean notificationEnabled;
	private String storeName;
	
	private Boolean isDeleted;
	private Boolean enableRefund;
	private POSModel posModel;
	private String simNumber;
	private String posDeviceId;
	private String msisdn;
	private Boolean customerPaymentPOS;
	private Boolean cashInPOS;
	private String ipAddress;
	// CR261
	private String lastLongitude;
	private String lastLatitude;
	
}