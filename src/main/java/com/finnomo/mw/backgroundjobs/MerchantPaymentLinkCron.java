package com.finnomo.mw.backgroundjobs;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import com.finnomo.mw.util.Utility;



@Component
@EnableScheduling
public class MerchantPaymentLinkCron {
	
	private final Logger log = LoggerFactory.getLogger("API_Log");
	
	@Value("${system.host.name}")
	private String hostName;
	
	@Autowired
	private MerchantPaymentLinkCronService merchantPaymentLinkCronService;
	
	//@Scheduled(cron = "${merchant.payment.link.expiry}")
	public void expirePaymentLink() {
		if (hostName.equalsIgnoreCase(Utility.getSystemHostName())) {
			log.info("Merchant payment link Cron Job ::: Started At {}", LocalDate.now());
			//merchantPaymentLinkCronService.expirePaymentLink();
			log.info("Merchant payment link Cron Job ::: End At {}", LocalDate.now());
		}
	}
}
