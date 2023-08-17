package com.finnomo.mw.dto;

import java.util.Map;

import com.finnomo.mw.enums.NotificationChannels;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueueDTO {

	private Long customerId;
	private Long agentId;

	private String txnId;

	private String lang;

	private Long requestId;

	private String codeConstant;

	private String actionType;

	private NotificationChannels notificationChannel;

	private Map<String, Object> additionalFields;

	private byte[] emailAttachment;
	private String notificationType;
	
	private String email;

}
