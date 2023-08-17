package com.finnomo.mw.service;

import java.util.Map;

import javax.validation.Valid;

import com.finnomo.mw.dto.QrDTO;

public interface ChannelAbstract {
	
	QrDTO setQRRequestAtttibutes(@Valid QrDTO qrDTO, Map<String, String> headers);

}
