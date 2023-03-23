package com.finnomo.mw.dto;

import java.util.Date;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class RidDetailsDTO {

	@ApiModelProperty(value = "type")
	private String type;

	@ApiModelProperty(value = "first name")
	private String firstName;

	@ApiModelProperty(value = "last / family name")
	private String familyName;

	@ApiModelProperty(value = "second Name")
	private String sndName;

	@ApiModelProperty(value = "third Name")
	private String trdName;

	@ApiModelProperty(value = "fourth Name")
	private String frtName;

	@ApiModelProperty(value = "gender")
	private String gender;

	@ApiModelProperty(value = "nationality")
	private String nationality;

	@ApiModelProperty(value = "birth date")
	private Date birthDate;

	@ApiModelProperty(value = "resident id")
	private String id;

	@ApiModelProperty(value = "resident id type")
	private String identificationType;

	@ApiModelProperty(value = "id expiry date")
	private Date idExpiryDate;

	@ApiModelProperty(value = "txnCode")
	private String txnCode;
}
