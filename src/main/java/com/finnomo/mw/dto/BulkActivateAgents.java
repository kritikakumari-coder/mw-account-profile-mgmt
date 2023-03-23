package com.finnomo.mw.dto;

import lombok.Data;

@Data
public class BulkActivateAgents {

	private int[] userIds;

	private String[] orgCodes;
}
