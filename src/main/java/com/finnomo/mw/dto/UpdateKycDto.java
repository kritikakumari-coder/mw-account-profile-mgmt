package com.finnomo.mw.dto;

import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.idtype.IdType;
import com.finnomo.mw.model.CustomerOperationLogging.OperationType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class UpdateKycDto extends AgentActionDto {

	private ResidentIdType residentIdType;
	private String residentId;
	private Long residentIdExpiryDate;
	private Long visaExpiryDate;
	private String visaNo;
	private Long dob;
	private String kycTicketType;
	private OperationType operationType;

//	for updateKyc Data
	private Long kycId;
	private KycStatus kycStatusType;

	private IdType idType;
	private IdDetail idDetail;
	private UserType userType;

}
