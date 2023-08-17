package com.finnomo.mw.service.impl;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.QrDTO;
import com.finnomo.mw.enums.QRType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.OnboardException;
import com.finnomo.mw.service.ChannelAbstract;
import com.finnomo.mw.util.One97PayWalletEncription;

@Service
public class POS implements ChannelAbstract{

	@Override
	public QrDTO setQRRequestAtttibutes(QrDTO qrDTO, Map<String, String> headers) {
		qrDTO.setQrCodeFor(UserType.TERMINAL);
		if(QRType.DYNAMIC.equals(qrDTO.getQrType()))
		{
			qrDTO.setDecryptedAmount(Double.parseDouble(One97PayWalletEncription.decrypt(qrDTO.getAmount())));
			if(qrDTO.getConvenienceFee()!=null)
				qrDTO.setDecryptedFee(Double.parseDouble(One97PayWalletEncription.decrypt(qrDTO.getConvenienceFee())));
			else
				throw new OnboardException(ResponseCodeConstant.INVALID_REQUEST_CODE);
		}
		return qrDTO;
		
	}
}
