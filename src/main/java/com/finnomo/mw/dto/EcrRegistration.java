package com.finnomo.mw.dto;

import java.sql.Timestamp;

import com.finnomo.mw.enums.EcrStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EcrRegistration {

    private Long id;

    private String mobile;

    private Long customerId;

    private String residentId;

    private String residentIdType;

    private String externalSystemRefId;

    private EcrStatus status;

    private String remarks;

    private Timestamp createdTimestamp;

    private Timestamp updatedTimestamp;
}
