package com.finnomo.mw.util;

import java.util.Locale;

public interface MessageService {

	String getMessage(String code);

	String getMessage(String code, Object[] args);

	String getMessage(String code, Object[] args, Locale locale);
}
