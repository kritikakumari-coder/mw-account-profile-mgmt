package com.finnomo.mw.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.enums.ModuleName;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="mw_notification_engagement_master")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEngagementMaster {
	
	public enum Platform{
		CUSTOMER_APP, MERCHANT_APP;
	}
	
	public enum CommunicationMode{
		SMS,EMAIL,NOTIFICATION;
	}
	
	@JsonIgnore
	@Id
	@Column(name="id")
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
	@SequenceGenerator(name = "id_Sequence", sequenceName = "SEQ_NM")
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(name = "click_action",nullable = false)
	private ClickAction clickAction;

	@Column(name="title")
	private String title;

	@Column(name = "title_discription")
	private String titleDiscription;
	
	@Column(name = "schedule_id")
	private String scheduleId;
	
	@Column(name = "target_action")
	private String targetAction;
	
	@Column(name = "target_action_data")
	private String targetActionData;
	
	@Column(name = "push_type")
	private String pushType;
	
	@Column(name = "code")
	private Integer code;
	
	@Column(name = "updated_by")
	private String updatedBy;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "communication_mode")
	private CommunicationMode communicationMode;
	
	@Column(name = "english_text")
	private String englishText;
	
	@Column(name = "hindi_text")
	private String hindiText;
	
	@Column(name = "arabic_text")
	private String arabicText;
	
	@Column(name = "email_subject")
	private String emailSubject;
	
	@Column(name = "agent_id")
	private String agentId;
	
	@Column(name = "dynamic_parameters")
	private String dynamicParameters;
	
	@Column(name = "is_active", nullable = false, columnDefinition = "NUMBER(1, 0) DEFAULT 1", length = 1)
	@Type(type = "org.hibernate.type.NumericBooleanType")
	private Boolean isActive;
	
	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "creation_time_Stamp",nullable = false, updatable = true)
	private Timestamp creationTimeStamp;

	@JsonIgnore
	@UpdateTimestamp
	@Column(name = "update_time_stamp",nullable = false, updatable = true)
	private Timestamp updateTimeStamp;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "module")
	private ModuleName module;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "platform",nullable = false)
	private Platform platform;
	

}