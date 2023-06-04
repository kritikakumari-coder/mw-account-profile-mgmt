package com.finnomo.mw.dto;

import javax.validation.constraints.NotBlank;

import com.finnomo.mw.enums.Status;
import com.finnomo.mw.enums.TerminalCategory;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author sagar.kalra
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TerminalUpdateRequestDTO {

	
	@ApiModelProperty(value = "terminal ID", required = false)
	private Long terminalId;	

	@ApiModelProperty(value = "terminal status", required = false)
	private Status status;

	@NotBlank(message = "Name cannot be null for a terminal")
	@ApiModelProperty(value = "terminal name", required = true)
	private String terminalName;

	@ApiModelProperty(value = "SSM latitude", required = false)
	private String ssmLatitude;

	@ApiModelProperty(value = "SSM longitude", required = false)
	private String ssmLongitude;

	@ApiModelProperty(value = "SSM address", required = false)
	private String ssmAddress;

	@ApiModelProperty(value = "SSM coordinates", required = false)
	private String ssmCoordinates;

	@ApiModelProperty(value = "created username for POS signup")
	private String userName;
	
	@ApiModelProperty(value = "created password for POS signup")
	private String encPassword;

	@ApiModelProperty(value = "Terminal Category")
	private TerminalCategory terminalCategory;
	
	private Boolean isLoginEnable;

}
