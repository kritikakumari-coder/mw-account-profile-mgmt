package com.finnomo.mw.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class XmlResponseDTO {
    
    private String responseId;
    private String responseType;

    private String messageId;
    private String messageCreateDateTime;

    private String originalMessageId;
    private String originalMessageType;
    private String responseStatus;
    private String responseCode;
    private String responseMessage;
}
