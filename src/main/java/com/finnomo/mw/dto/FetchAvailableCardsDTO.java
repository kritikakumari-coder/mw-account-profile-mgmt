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
    
	public FetchAvailableCardsDTO(String maskedCardNo, String kitNo, CardActivationStatus activationStatus,
			WpsCardType cardType, CardStatus status,Timestamp updatedTimstamp) {
		this.maskedCardNo = maskedCardNo;
		this.kitNo = kitNo;
		this.cardType = cardType;
		this.status = status;
		this.activationStatus = activationStatus;
		this.updatedTimstamp = updatedTimstamp;
	}
}
