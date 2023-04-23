package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.AgentCreateUpdateDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.StoreUpdateDto;
import com.finnomo.mw.service.AgentUpdateService;
import com.finnomo.mw.service.StoreUpdateService;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@RestController
@RequestMapping(APIConstants.API_VERSIONING + APIConstants.UPDATE)
@Slf4j
public class StoreUpdateController {

	@Autowired
	private StoreUpdateService storeUpdateService;
	
	@Autowired
	private AgentUpdateService agentUpdateService;

	@PostMapping(value = APIConstants.STORE)
	public ResponseEntity<ResponseDTO> updateStore(HttpServletRequest request,
			@RequestBody StoreUpdateDto storeUpdateDto) {
		log.info("updateStore() started with request: {}", storeUpdateDto);
		ResponseDTO responseDTO = storeUpdateService.updateStore(request, storeUpdateDto);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}
	
	@PostMapping(value = APIConstants.AGENT)
	public ResponseEntity<ResponseDTO> updateAgent(HttpServletRequest request,
			@Valid @RequestBody AgentCreateUpdateDTO agentUpdateDto) {
		log.info("updateStore() started with request: {}", agentUpdateDto);
		ResponseDTO responseDTO = agentUpdateService.updateAgent(request, agentUpdateDto);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

}
