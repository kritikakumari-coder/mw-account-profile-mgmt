package com.finnomo.mw.dto;

import java.sql.Timestamp;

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
public class AgentLevelDataD {

	private Long agentLevelId;

	private Long customerId;

	private String module;

	private String recordId;

	private String l1AgentId;

	private String l1AgentName;

	private String l1ApproveReason;

	private String l1ApproveComment;

	private String l1ApproveStatus;

	private String l2ApproveStatus;

	private String l2AgentId;

	private String l2AgentName;

	private String l2ApproveReason;

	private String l2ApproveComment;

	private Timestamp l2ApproveDateTime;

	private Timestamp l1ApproveDateTime;

	Timestamp creationDateTime;

	Timestamp updateTimestamp;

}
