package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.finnomo.mw.enums.ResidentIdType;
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
public class UpdateKycDto {

	@NotBlank(message = "rid Can not be blank")
	private String residentId;
	private Long residentIdExpiryDate;
	private Long visaExpiryDate;
	private String visaNo;
	private Long dob;
	private String kycTicketType;
	private String kycTicketId;
	@NotNull
	private ResidentIdType residentIdType;
	private OperationType operationType;

	private Long customerId;
	private IdType idType;
	private IdDetail idDetail;

}
