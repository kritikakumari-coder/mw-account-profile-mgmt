package com.finnomo.mw.dto;

import com.finnomo.mw.enums.ResidentIdType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentUpdateReqDTO {

	@Schema(description = "This is agent id field")
	private Long agentId;

	@Schema(description = "This is agent type agentRole")
	private String agentRole;

	@Schema(description = "This is email id field")
	private String email;

	@Schema(description = "This is full name field")
	private String fullName;

	@Schema(description = "This is mobile field")
	private String mobile;

	@Schema(description = "This is customer id field")
	private String customerId;

	@Schema(description = "This is siebel user name field")
	private String siebelUserName;

	@Schema(description = "This is store id field")
	private Long storeId;

	@Schema(description = "This is organization code field")
	private String organizationCode;
	
	@Schema(description = "This is idType field")
	private ResidentIdType idType;
	
	@Schema(description = "This is idNumber field")
	private String idNumber;
	
	@Schema(description = "This is ecrAgentName field")
	private String ecrAgentName;

}
