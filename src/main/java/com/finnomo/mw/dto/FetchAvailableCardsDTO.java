package com.finnomo.mw.dto;

import com.finnomo.mw.enums.CardActivationStatus;
import com.finnomo.mw.enums.CardStatus;
import com.finnomo.mw.enums.WpsCardType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FetchAvailableCardsDTO {
    private String maskedCardNo;
    private String kitNo;
    private CardActivationStatus activationStatus;
    WpsCardType cardType;
    private CardStatus status;
    private Boolean isSdkUnlocked;
    private String tutorialUrl;
}
