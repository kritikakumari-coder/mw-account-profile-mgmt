package com.finnomo.mw.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.service.ChannelAbstract;

@Service
public class ChannelFactory {
	
	@Autowired
	private POS pos;
	@Autowired
	private WEB web;
	@Autowired
	private APP app;
	
	public ChannelAbstract getChannel(Channel channel) {

		switch (channel) {
		case APP:
			return app;
		case WEB:
			return web;
		case POS:
			return pos;
		default:
			return null;
		}
	}

}
