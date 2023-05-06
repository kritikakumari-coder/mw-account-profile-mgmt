package com.finnomo.mw.util;

import java.util.Locale;

import javax.servlet.http.HttpServletRequest;

public interface MessageService {

	String getMessage(String code, Object[] args, HttpServletRequest request);
	String getMessage(String code, HttpServletRequest request);
	String getMessage(String code, Object... args);
	String getMessage(String code, Object[] args,Locale locale);
	String getMessage(String code);
	String getMessage(String code,Locale locale);
}
