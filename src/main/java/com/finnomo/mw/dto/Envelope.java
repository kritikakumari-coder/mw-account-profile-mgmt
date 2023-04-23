package com.finnomo.mw.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Envelope {

    private String id;
    private String type;
    private String format;
    private String date;
    private String signature;
    private Object content;

}
