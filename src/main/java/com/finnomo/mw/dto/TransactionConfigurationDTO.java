package com.finnomo.mw.dto;

import lombok.*;

import java.sql.Timestamp;

@Setter
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class TransactionConfigurationDTO {

    private Long id;
    private String transactionType; //transactionType
    private Boolean isActive;
    private Timestamp createdTime;
    private Timestamp updateTimestamp;
}
