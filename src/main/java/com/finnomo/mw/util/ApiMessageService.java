package com.finnomo.mw.util;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service("api")
public class ApiMessageService implements MessageService {

	@Autowired
	@Qualifier("apiMessageSource")
	MessageSource messageSource;

	public String getMessage(String code) {
		try {
			Locale locale = LocaleContextHolder.getLocale();
			return callMessageSource(code, null, locale);
		} catch (Exception e) {
			log.error(ApplicationConstants.EXCEPTION_IN_GETTING_LOCALE_FROM_LOCALE_CONTEXT_HOLDER, e.getMessage());
			return null;
		}
	}

	private String callMessageSource(String code, Object[] args, Locale locale) {
		try {
			return messageSource.getMessage(code, args, locale);
		} catch (NoSuchMessageException e) {
			log.error("NoSuchMessageException - {}", e.getMessage());
			return null;
		}
	}

	public String getMessage(String code, Object[] args) {
		try {
			Locale locale = LocaleContextHolder.getLocale();
			return callMessageSource(code, args, locale);
		} catch (Exception e) {
			log.error("Exception in getting locale from LocaleContextHolder {}", e.getMessage());
			return null;
		}
	}

	public String getMessage(String code, Object[] args, Locale locale) {
		try {
			return callMessageSource(code, args, locale);
		} catch (Exception e) {
			log.error(ApplicationConstants.EXCEPTION_IN_GETTING_LOCALE_FROM_LOCALE_CONTEXT_HOLDER, e.getMessage());
			return null;
		}
	}
}
