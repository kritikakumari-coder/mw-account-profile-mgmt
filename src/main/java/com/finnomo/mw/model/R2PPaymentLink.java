package com.finnomo.mw.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.sql.Timestamp;

@Setter
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "MW_R2P_PAYMENT_LINK")
public class R2PPaymentLink {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_Sequence")
    @SequenceGenerator(name = "id_Sequence", sequenceName = "ID_SEQ")
    @Column(name = "id")
    private Long id;
    @Column(name = "REQUESTER_ID")
    private Long requesterId; //requester
    @Column(name = "REQUESTEE_ID")
    private Long requesteeId;
    @Column(name = "PAYMENT_UNIQUE_CODE")
    private String paymentUniqueCode;
    @Column(name = "DEEP_LINK")
    private String deepLink;
    @Column(name = "AMOUNT")
    private Double amount;
    @Column(name = "REQUESTER_REMARKS")
    private String requesterRemarks;
    @Column(name = "REQUESTEE_REMARKS")
    private String requesteeRemarks;//payerRemarks
    @Column(name = "REQUEST_METHOD")
    private String requestMethod;
    @Column(name = "API_NAME")
    private String apiName;
    @Column(name = "IS_FAVOURITE")
    private Boolean isFavourite;
    @Column(name = "IS_ACTIVE")
    private Boolean isActive;

    @CreationTimestamp
    @Column(name = "CREATION_TIMESTAMP", nullable = false, columnDefinition = "timestamp DEFAULT SYSTIMESTAMP",
            updatable = false
    )
    private Timestamp createdTime;

    @Column(
            name       = "UPDATE_TIMESTAMP",
            nullable   = true,
            updatable  = true,
            insertable = true      // false to set it on insert
    )
    Timestamp updateTimeStamp;


    @Column(
            name       = "EXPIRY_TIMESTAMP",
            nullable   = true,
            updatable  = true,
            insertable = true      // false to set it on insert
    )
    Timestamp expiryTimeStamp;

    @Column(name = "REQUEST_BODY")
    private String requestBody;

    //maintain an enum in this class which will contain the status
    // expired will be changed to status
    //this field will store the status of the payment link
    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS")
    private Status status;

    //this field will be used to store the transaction status
    @Column(name = "TRANSACTION_STATUS")
    private String transactionStatus;

    @Column(name = "TRANSACTION_STATUS_DATETIME", columnDefinition = "timestamp DEFAULT SYSTIMESTAMP")
    Timestamp transactionStatusDateTime;

    @Column(name = "PARAM1")
    private String param1; // fileIds received from the FE will be stored in param1
    @Column(name = "PARAM2")
    private String param2; // param2 will contain the txnId if txn is Paid or partial paid

    @Lob
    @Column(name = "PARAM3")
    private String param3;
    @Column(name = "PARAM4")
    private String param4;

    //added 4 generic columns, data type String. param names can be par1,param2,param3,param4.
    //file ids can be stored in 1st column.

    public enum Status {
        REJECTED, EXPIRED, PAID, PARTIAL_PAID, PENDING
    }
}
