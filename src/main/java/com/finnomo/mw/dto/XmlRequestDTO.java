package com.finnomo.mw.dto;

import java.util.Date;

import com.finnomo.mw.enums.QcbRequestType;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class XmlRequestDTO {
    private String requestId;
    private QcbRequestType requestType;

    private String messageId;
    private Date messageCreateDateTime;

    private String participantId;

    private Long customerId;

    private String qcbCustomerId;
    private String customerIdType;
    private String customerIdIssuingCountryCode;
    private String customerType;
    private String customerName;
    private String customerRegDate;

    private String accountServiceNumber;
    private String accountType;
    private String accountRegistrationCode;
    private Boolean accountIsBanked;
    private String accountCurrency;
    private Boolean accountIsDefault;

    private String countryCode;
    private String mobileNumber;

}
