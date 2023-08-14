package com.finnomo.mw.util;

import org.springframework.stereotype.Component;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.TransactionAction;
import com.finnomo.mw.enums.TransactionType;
import com.finnomo.mw.model.CustomerProfile;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class VelocityServiceUtility {
	
	
	
	public ResponseDTO customerKycCheck(CustomerProfile customerProfile, TransactionAction credit,
			TransactionType peertomerchantTransfer) {
		// TODO Auto-generated method stub
		return null;
	}

}
