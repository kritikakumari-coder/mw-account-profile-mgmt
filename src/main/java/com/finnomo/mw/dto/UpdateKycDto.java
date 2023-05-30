package com.finnomo.mw.dto;

import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.idtype.IdType;
import com.finnomo.mw.model.CustomerOperationLogging.OperationType;

import io.swagger.v3.oas.annotations.media.Schema;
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

	@Schema(description = "This is resident Id type field")
	private ResidentIdType residentIdType;
	@Schema(description = "This is resident id field")
	private String residentId;
	@Schema(description = "This is resident Id Expiry field")
	private Long residentIdExpiryDate;
	@Schema(description = "This is visa Expiry field")
	private Long visaExpiryDate;
	@Schema(description = "This is visa number field")
	private String visaNo;
	@Schema(description = "This is date of birth field")
	private Long dob;
	@Schema(description = "This is kyc Ticket type field")
	private String kycTicketType;
	@Schema(description = "This is operatio type field")
	private OperationType operationType;

//	for updateKyc Data
	private Long kycId;
	private KycStatus kycStatusType;

	private IdType idType;
	private IdDetail idDetail;
	private UserType userType;

}
