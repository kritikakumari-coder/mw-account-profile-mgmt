package com.finnomo.mw.dto;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.finnomo.mw.enums.QRType;
import com.finnomo.mw.enums.UserType;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(Include. NON_NULL)
public class QrDTO {
	
	@Enumerated(EnumType.STRING)
	@ApiModelProperty(value = "userType (UserType)", required = false)
	@Schema(description = "This is userType", required = false)
	private UserType qrCodeFor;
	
	@Enumerated(EnumType.STRING)
	@ApiModelProperty(value = "qrType (QRType)", required = false)
	@Schema(description = "This is qrType", required = false)
	private QRType qrType;
	
	@ApiModelProperty(value = "amount (double)", required = false)
	@Schema(description = "This is amount", required = false)
	private String amount;
	
	@ApiModelProperty(value = "convenienceFee (double)", required = false)
	@Schema(description = "This is convenienceFee", required = false)
	private String convenienceFee;
	
	@ApiModelProperty(value = "currencyCode (String)", required = false)
	@Schema(description = "This is currencyCode", required = false)
	private String currencyCode;
	
	@ApiModelProperty(value = "id (Long)", required = false)
	@Schema(description = "This is custId/storeId/terminalId/OrgId", required = false)
	private Long id;
	
	@ApiModelProperty(value = "qrCode (String)", required = false)
	@Schema(description = "This is qrCode image(base64 encoded)", required = false)
	private String qrCode;
	
	//for response
	private QRCodeAttributes genericQRCodeData;
	
	//internal use
	@JsonIgnore
	private Double decryptedAmount;
	@JsonIgnore
	private Double decryptedFee;
	@JsonIgnore
	private Long terminalId;
	@JsonIgnore
	private Long storeId;
	@JsonIgnore
	private Long orgId;

	private Boolean isGallery;
	
}
