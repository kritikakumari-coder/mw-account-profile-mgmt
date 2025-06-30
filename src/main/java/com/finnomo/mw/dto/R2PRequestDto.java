package com.finnomo.mw.dto;

import com.finnomo.mw.model.R2PPaymentLink;
import lombok.*;

@Setter
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class R2PRequestDto {

    private Long id;
    private String transactionType;
    private String paymentUniqueCode;
    private String remarks;//this will always have requestee(payer) remarks
    private R2PPaymentLink.Status status;
    private String txnId;
    private String transactionStatus;
}
