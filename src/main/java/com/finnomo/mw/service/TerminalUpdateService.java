package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TerminalUpdateRequestDTO;

public interface TerminalUpdateService {
	
	ResponseDTO updateTerminal(HttpServletRequest request, @Valid TerminalUpdateRequestDTO updateTerminalDTO);

}
