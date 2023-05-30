package com.finnomo.mw.dto;

import com.finnomo.mw.model.AgentDetail.AgentLevel;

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
	private Long id;

	@Schema(description = "This is agent level field")
	private AgentLevel agentLevel;

	@Schema(description = "This is agent type field")
	private String agentType;

	@Schema(description = "This is create tech user field")
	private String createTechUser;

	@Schema(description = "This is email id field")
	private String emailId;

	@Schema(description = "This is first name field")
	private String firstName;

	@Schema(description = "This is mobile field")
	private String msisdn;

	@Schema(description = "This is organization id field")
	private String organisationId;

	@Schema(description = "This is siebel user name field")
	private String siebelUsername;

	@Schema(description = "This is store id field")
	private String storeId;

	@Schema(description = "This is created by field")
	private String createdBy;

	@Schema(description = "This is organization code field")
	private String organizationCode;

	@Schema(description = "This is data access field")
	private String dataAccess;

}
