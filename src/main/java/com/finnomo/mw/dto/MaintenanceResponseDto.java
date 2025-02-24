package com.finnomo.mw.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
@ToString
public class MaintenanceResponseDto {

    private Long fcProfileCustomerId;
    private Boolean isDefault;
    private String qmpAlias;
}
