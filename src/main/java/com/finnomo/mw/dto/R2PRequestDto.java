package com.finnomo.mw.dto;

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
    private String status;
    private String txnId;

}
