package com.finnomo.mw.enums;

public enum QcbRequestType {
    
    RECORD_OPENING("CSTMRREG.01"),
    RECORD_MAINTENANCE("CSTMRREG.02"),
    RECORD_CLOSING("CSTMRREG.03"),
    ACCOUNT_OPENING("CSTMRREG.06"),
    ACCOUNT_MAINTENANCE("CSTMRREG.07"),
    ACCOUNT_CLOSING("CSTMRREG.08"),
    PAYMENT_REFUND("PACS.004"),
    PAYMENT_TRANSFER("PACS.008"),
    PAYMENT_ENQUIRY("PACS.028");

    private String value;

    private QcbRequestType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}

