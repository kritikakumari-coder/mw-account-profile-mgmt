package com.finnomo.mw.dto;

import java.sql.Timestamp;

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

    private String status;

    private String remarks;

    private Timestamp createdTimestamp;

    private Timestamp updatedTimestamp;
}
