package com.finnomo.mw.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class MoengagePIIRequestDTO {

    private String type;
    private List<Element> elements;

    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    public static class Element {
        private String type;
        private String customer_id;
        private Attributes attributes;
    }

    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    public static class Attributes {
        private String email;
        private String mobile_number;
    }
}
