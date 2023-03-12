package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.finnomo.mw.util.MessageService;

@Service
public class UserBasedMessageService {

	@Autowired
	@Qualifier("api")
	MessageService messageService;
	
	public String getLocalizedMsg(String code) {
		return messageService.getMessage(code);
	}
}
