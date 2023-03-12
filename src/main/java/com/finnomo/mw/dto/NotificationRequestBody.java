package com.finnomo.mw.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequestBody {

	private List<NotificationIdentifier> notificationIdentifierList;
	
	@JsonProperty("registration_ids")
	private List<String> requestIds;
	private NotificationBody notification;

	private NotificationData data;
	private AdditionalPayloadData additionalPayloadData;
}
