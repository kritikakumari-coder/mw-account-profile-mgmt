package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@AllArgsConstructor
public class CronStatusMessage {
    private String cronStatus;
    private String cronMessage;
    private String correlationID;
}


