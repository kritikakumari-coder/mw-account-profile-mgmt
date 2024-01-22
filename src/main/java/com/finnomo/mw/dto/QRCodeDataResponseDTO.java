package com.finnomo.mw.dto;

import com.finnomo.mw.enums.QRType;
import com.finnomo.mw.model.KarawaPayments;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class QRCodeDataResponseDTO extends ResponseDTO{

    private QRType qrCodeType;
    private QRCodeAttributes genericQRCodeData;
    private KarawaPayments karawaQRCodeData;
    private DebitCardQRCodeData debitCardQRCodeData;
}
