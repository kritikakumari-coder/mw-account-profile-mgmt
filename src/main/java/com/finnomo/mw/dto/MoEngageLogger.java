package com.finnomo.mw.dto;

import java.sql.Timestamp;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MoEngageLogger {

        private Long id;
    
        private String requestId;
    
        private String responseId;
    
        private Integer statusCode;
    
        private String statusMessage;

        private String moengageUrl;
    
        private String requestBody;
    
        private String responseBody;
    
        private Timestamp createTimestamp;
    
        private Timestamp updateTimestamp;
    
}


