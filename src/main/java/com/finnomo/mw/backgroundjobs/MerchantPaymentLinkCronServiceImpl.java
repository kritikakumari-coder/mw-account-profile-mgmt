package com.finnomo.mw.backgroundjobs;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.finnomo.mw.dto.MerchantPaymentLinkDTO;
import com.finnomo.mw.repo.MerchantPaymentLinkRepository;

@Component
public class MerchantPaymentLinkCronServiceImpl implements MerchantPaymentLinkCronService{
	
	private final Logger log = LoggerFactory.getLogger("API_Log");
	
	@Value("${merchant.payment.link.expiry.days}")
	private Integer days;
	
	@Autowired
	private MerchantPaymentLinkRepository merchantPaymentLinkRepo;
	
	@Override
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
            List <MerchantPaymentLinkDTO> dctList = new ArrayList<>();
            List<MerchantPaymentLinkDTO> listLink =  merchantPaymentLinkRepo.findOldLinks(new SimpleDateFormat("dd-MM-yy").parse(dateBefore), false);
            if(!listLink.isEmpty()) {
            	for(MerchantPaymentLinkDTO link : listLink) {
                    link.setExpired(true);
                    dctList.add(link);
            	}
            	merchantPaymentLinkRepo.saveAll(dctList);
            }
        }
        catch (ParseException e) {   
            log.error("Error occured while expiring payment links ",e);   
        }   
		log.info("Merchant payment link link expiry successful");
	}

}
