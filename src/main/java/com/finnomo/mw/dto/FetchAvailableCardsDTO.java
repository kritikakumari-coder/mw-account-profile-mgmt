package com.finnomo.mw.dto;

import java.sql.Timestamp;

import com.finnomo.mw.enums.CardActivationStatus;
import com.finnomo.mw.enums.CardStatus;
import com.finnomo.mw.enums.WpsCardType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class FetchAvailableCardsDTO {
    private String maskedCardNo;
    private String kitNo;
    private CardActivationStatus activationStatus;
    private WpsCardType cardType;
    private CardStatus status;
    private Boolean isSdkUnlocked;
    private String tutorialUrl;
	private Timestamp updatedTimstamp;
	private String requestStatus;
	private String statusDesc;
	private String storeId;
	private String cardDeliveryAddress;
	private String cardRequestStatus;
	private String collectionReference;
	private String batchNo;
	private Timestamp collectionDate;
	private Long customerId;
	private String orgId;
	private String orgName;
	private String employerOrgId;
	private String employerOrgName;
}
