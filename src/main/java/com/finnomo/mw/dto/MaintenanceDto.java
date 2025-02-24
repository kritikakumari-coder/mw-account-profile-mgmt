package com.finnomo.mw.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
@ToString
public class MaintenanceDto {

    private Long customerId;
    private Boolean defaultWallet;
    private String accountAlias;
}
