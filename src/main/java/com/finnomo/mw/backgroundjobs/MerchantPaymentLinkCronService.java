package com.finnomo.mw.backgroundjobs;

import org.springframework.stereotype.Service;

@Service
public interface MerchantPaymentLinkCronService {

	void expirePaymentLink();

}
