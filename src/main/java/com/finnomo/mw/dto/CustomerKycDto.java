package com.finnomo.mw.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.KycType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerKycDto implements Serializable {

	private static final long serialVersionUID = 8045094438176202156L;

	@JsonProperty(value = "customerId")
	private Long customerId;

	@JsonProperty(value = "kycDetailsId")
	private Long kycDetailsId;

	@JsonProperty(value = "kycType")
	private KycType kycType;

	@JsonProperty(value = "kycStatus")
	private KycStatus kycStatus;

	@JsonProperty(value = "residentId")
	private String residentId;

	@JsonProperty(value = "ridExpiryDate")
	private Long ridExpiryDate;

	@JsonProperty(value = "kycTicketId")
	private String kycTicketId;

	@JsonProperty(value = "referanceId")
	private String referanceId;

	@JsonProperty(value = "isEnabled")
	private Boolean isEnabled;

	@JsonProperty(value = "ticketType")
	private String ticketType;
}
