package com.finnomo.mw.model;

import com.finnomo.mw.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class TransactionConfiguration {


    private TransactionType transactionType;

    private Boolean txnAllowKycExpired;

    private Long customerId;

    private Boolean skipKycLockCheck;

    private String tempUnlockDays;

    private Timestamp creationDateTime;

    private Timestamp lockExpiryDate;

    Timestamp updatedTimestamp;
}