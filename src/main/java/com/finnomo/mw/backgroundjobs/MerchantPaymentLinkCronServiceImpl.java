package com.finnomo.mw.backgroundjobs;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.finnomo.mw.dto.MerchantPaymentLinkDTO;
import com.finnomo.mw.repo.MerchantPaymentLinkRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class MerchantPaymentLinkCronServiceImpl implements MerchantPaymentLinkCronService{
	
	@Value("${merchant.payment.link.expiry.days}")
	private Integer days;
	
	@Autowired
	private MerchantPaymentLinkRepository merchantPaymentLinkRepo;
	
	@Override
	@Scheduled(cron = "${merchant.payment.link.expiry}")
	public void expirePaymentLink() {
		String pattern = "dd-MM-yy";
		SimpleDateFormat obj = new SimpleDateFormat(pattern); 
        LocalDateTime now = LocalDateTime.now(); 
        DateTimeFormatter dtFormat = DateTimeFormatter.ofPattern(pattern);
        String systemDate = now.format(dtFormat);
        try {   
        	Calendar cal = Calendar.getInstance();  
        	cal.setTime(obj.parse(systemDate));  
        	cal.add(Calendar.DAY_OF_MONTH, -days);  
            String dateBefore = obj.format(cal.getTime()); 
            log.info("Deactivating payment links generated before : {}",dateBefore);
            List<MerchantPaymentLinkDTO> listLink =  merchantPaymentLinkRepo.findOldLinks(new SimpleDateFormat("dd-MM-yy").parse(dateBefore), false);
            if(!listLink.isEmpty()) {
            	log.info("Records fetched : {}",listLink.size());
            	for(MerchantPaymentLinkDTO link : listLink) {
            		log.info("Expiring link with payment link : {}",link.getPaymentLink());
                    link.setExpired(true);
                    merchantPaymentLinkRepo.save(link);
                    log.info("Expired link with payment link : {}",link.getPaymentLink());
            	}
            }
        }
        catch (ParseException e) {   
            log.error("Error occured while expiring payment links ",ExceptionUtils.getStackTrace(e));   
        }   
		log.info("Merchant payment link link expiry successful");
	}

}
