package com.finnomo.mw.dto;

import java.sql.Timestamp;

import com.finnomo.mw.enums.BORequestType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentLevelDataDTO {

	private Long agentLevelId;

	private Long customerId;

	private BORequestType module;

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
