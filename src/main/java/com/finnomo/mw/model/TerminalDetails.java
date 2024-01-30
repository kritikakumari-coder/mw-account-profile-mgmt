package com.finnomo.mw.model;

import java.io.Serializable;
import java.sql.Timestamp;

import com.finnomo.mw.enums.Status;
import com.finnomo.mw.enums.TerminalCategory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class TerminalDetails implements Serializable {

	public enum POSModel {
		CS50, K11
	}
	
	private static final long serialVersionUID = 4308939260227908367L;
	private Long terminalId;
	private String terminalName;
	private Long parentOrganizationId;
	private Long storeId;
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
	
	@Builder.Default
	private Boolean notificationEnabled = true;
	
	private Boolean isDeleted;

	// CR179A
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
