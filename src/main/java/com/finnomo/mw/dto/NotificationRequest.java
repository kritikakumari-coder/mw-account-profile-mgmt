package com.finnomo.mw.dto;

public class NotificationRequest {
	
	private NotificationRequestHeader requestHeader;
	private NotificationRequestBody requestBody;
	private String txnType;
	private String notificationType;
	private String appName;
	
	
	public String getAppName() {
		return appName;
	}
	public void setAppName(String appName) {
		this.appName = appName;
	}
	public String getNotificationType() {
		return notificationType;
	}
	public void setNotificationType(String notificationType) {
		this.notificationType = notificationType;
	}
	public String getTxnType() {
		return txnType;
	}
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	public NotificationRequestHeader getRequestHeader() {
		return requestHeader;
	}
	public void setRequestHeader(NotificationRequestHeader requestHeader) {
		this.requestHeader = requestHeader;
	}
	public NotificationRequestBody getRequestBody() {
		return requestBody;
	}
	public void setRequestBody(NotificationRequestBody requestBody) {
		this.requestBody = requestBody;
	}
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("NotificationRequest [requestHeader=");
		builder.append(requestHeader);
		builder.append(", requestBody=");
		builder.append(requestBody);
		builder.append(", txnType=");
		builder.append(txnType);
		builder.append(", notificationType=");
		builder.append(notificationType);
		builder.append(", appName=");
		builder.append(appName);
		builder.append("]");
		return builder.toString();
	}

}
