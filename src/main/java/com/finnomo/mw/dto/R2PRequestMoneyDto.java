package com.finnomo.mw.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class R2PRequestMoneyDto {

    private String requesteeMobileNumber;
    private Double amount;
    // optional fields
    private List<MultipartFile> files;
    private String remarks;
    private String paymentLink;
    private String shortPaymentLink;
    private String paymentCode;


}
