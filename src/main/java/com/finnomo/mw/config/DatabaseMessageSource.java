package com.finnomo.mw.config;

import com.finnomo.mw.model.ResponseMessages;
import com.finnomo.mw.repo.ResponseMessagesRepository;

import java.text.MessageFormat;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

public class DatabaseMessageSource extends ReloadableResourceBundleMessageSource{

	@Autowired
	ResponseMessagesRepository responseMessagesRepository;
	
    @Override
    protected MessageFormat resolveCode(String code, Locale local) {
    	
    	ResponseMessages myObj = responseMessagesRepository.findByCode(code);

        MessageFormat format;

        if (myObj!= null && myObj.getMessage(local.getLanguage()) != null) {

            format = new MessageFormat(myObj.getMessage(local.getLanguage()), local);

        } else {

            format = super.resolveCode(code, local);

        }

        return format;

    }

    @Override
    protected String resolveCodeWithoutArguments(String code, Locale locale) {

        ResponseMessages myObj = responseMessagesRepository.findByCode(code);

        String format;

        if (myObj != null && myObj.getMessage(locale.getLanguage()) != null) {

            format = myObj.getMessage(locale.getLanguage());	

        } else {

            format = super.resolveCodeWithoutArguments(code, locale);

        }

        return format;

    }


}
