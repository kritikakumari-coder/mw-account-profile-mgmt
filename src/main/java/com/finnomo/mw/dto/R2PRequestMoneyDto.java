package com.finnomo.mw.dto;

import lombok.Data;


@Data
public class R2PRequestMoneyDto {

    private String requesteeMobileNumber;
    private Double amount;
    private Long requesterId;
    // optional fields
    private String fileIds;
    private String remarks;
    private String paymentLink;
    private String shortPaymentLink;
    private String paymentCode;


}
