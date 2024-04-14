package com.finnomo.mw.service.impl;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.QrDTO;
import com.finnomo.mw.enums.QRType;
import com.finnomo.mw.service.ChannelAbstract;
import com.finnomo.mw.util.One97PayWalletWebEncription;

@Service
public class WEB implements ChannelAbstract{

	@Override
	public QrDTO setQRRequestAtttibutes(QrDTO qrDTO, Map<String, String> headers) {
		if(QRType.DYNAMIC.equals(qrDTO.getQrType()))
		{
			qrDTO.setDecryptedAmount(Double.parseDouble(One97PayWalletWebEncription.decrypt(qrDTO.getAmount())));
			if(qrDTO.getConvenienceFee()!=null)
				qrDTO.setDecryptedFee(Double.parseDouble(One97PayWalletWebEncription.decrypt(qrDTO.getConvenienceFee())));
			else
				qrDTO.setDecryptedFee(0.0);
		}
		return qrDTO;
		
	}
}
