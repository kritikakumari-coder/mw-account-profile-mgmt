package com.finnomo.mw.service.impl;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.QrDTO;
import com.finnomo.mw.enums.QRType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.OnboardException;
import com.finnomo.mw.service.ChannelAbstract;
import com.finnomo.mw.util.One97PayWalletEncription;

@Service
public class APP implements ChannelAbstract{

	@Override
	public QrDTO setQRRequestAtttibutes(QrDTO qrDTO, Map<String, String> headers) {
		
		if(UserType.CUSTOMER.name().equals(headers.get(ApplicationConstants.USER_TYPE.toLowerCase())))
		{
			qrDTO.setId(Long.parseLong(headers.get(ApplicationConstants.CUSTOMER_ID.toLowerCase())));
			qrDTO.setQrCodeFor(UserType.CUSTOMER);
		}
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
