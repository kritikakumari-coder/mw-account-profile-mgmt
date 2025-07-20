package com.finnomo.mw.dto;


import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class R2PRequestLinkInfo {
    private boolean isPendingPaymentLink;
    private String paymentUniqueCode;
    private String transactionType;

}