package com.finnomo.mw.util;

public interface MessageService {

	String getMessage(String code);

	String getMessage(String code, Object[] args);
}
