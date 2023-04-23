package com.finnomo.mw.dto;

import java.io.Serializable;
import java.util.Map;

import com.finnomo.mw.model.CustomerProfile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class NotificationWrapper implements Serializable {

	private static final long serialVersionUID = 1L;
	private Long requestId;
//	private String txnType;
	private String key;

	private String lang;

	private String notificationType;
	private CustomerProfile customerProfile;
	private Map<String, Object> other;

	private String codeConstant;

}