package com.finnomo.mw.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
@ToString
public class MaintenanceResponseDto {

    private Long fcProfileCustomerId;
    private Boolean isDefault;
    private String qmpAlias;

    private String responseId;
    private String responseType;
    private String messageId;
    private String messageCreateDateTime;
    private String originalMessageId;
    private String originalMessageType;
    private String responseStatus;
    private String responseCode;
    private String responseMessage;
    private String customerName;
    private String customerType;
    private String reasonCode;
    private String reply;
    private String defaultAccountRegistrationCode;
    private String originalMessageReasonCode;
    private String originalMessageNarration;
    private String accountAlias;


}
