package com.finnomo.mw.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdjustmentUserDetailsDTO {

    private String customerId;
    private String mobileNumber;
    private String walletId;
    private String userName;
    private String userType;


}
