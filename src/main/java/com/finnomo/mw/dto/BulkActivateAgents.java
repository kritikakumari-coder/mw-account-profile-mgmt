package com.finnomo.mw.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class BulkActivateAgents {

	@Schema(description = "This is userIds field")
	private int[] userIds;

	@Schema(description = "This is org codes field")
	private String[] orgCodes;
}
