package com.finnomo.mw.dto;

import org.springframework.beans.factory.annotation.Value;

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
public class NotificationBody {
	private String title;
	private String message;
	private String campaignId;
	private String scheduleId;
	private String largeIconUrl;
	private String bigPictureUrl;
	private String targetActionData;
	private String targetAction;
	private String pushType;
	private String sound;
	private String clickAction;
	private String body;
	private String icon;

	@Value("normal")
	private String priority;

}
