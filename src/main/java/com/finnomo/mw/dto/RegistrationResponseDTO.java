package com.finnomo.mw.dto;

import com.google.gson.Gson;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RegistrationResponseDTO extends XmlResponseDTO {

    private String originalMessageReasonCode;
    private String originalMessageNarration;

    public String toJson() {
        return new Gson().toJson(this);
    }
}
