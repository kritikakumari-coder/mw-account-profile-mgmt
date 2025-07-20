package com.finnomo.mw.dto;

import java.util.Map;

import com.finnomo.mw.enums.NotificationChannels;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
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
