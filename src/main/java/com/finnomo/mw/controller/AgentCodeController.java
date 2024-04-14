package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.dto.AgentCodeConfigDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UploadAgentCodeDto;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;
import com.finnomo.mw.service.AgentCodeConfigService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.AGENT)
@Slf4j
public class AgentCodeController {

	@Autowired
	private AgentCodeConfigService agentCodeConfigService;

	@GetMapping(value = APIConstants.FETCH)
	@Operation(summary = "This API is used to fetch agent code list")
	public ResponseEntity<ResponseDTO> fetchAgentCodeList(HttpServletRequest request,
			@Schema(description = "This is agent Type field") @RequestParam AgentType agentType,
			@PageableDefault(page = 0, size = 1, sort = { "agentCode" }) Pageable pageable) {
		log.info("fetchAgentCodeList started for agentType: {}", agentType);
		ResponseDTO responseDTO = agentCodeConfigService.getAgentCodeConfig(request, pageable, agentType);
		log.info("fetchAgentCodeList completed for agentType: {}", agentType);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.UPDATE)
	@Operation(summary = "This API is used to update agent code")
	public ResponseEntity<ResponseDTO> updateAgentCodeConfig(HttpServletRequest request,
			@RequestBody AgentCodeConfigDto agentCodeConfigDto) {
		log.info("updateAgentCodeConfig started request: {}", agentCodeConfigDto);
		ResponseDTO responseDTO = agentCodeConfigService.updateAgentCodeConfig(request, agentCodeConfigDto);
		log.info("updateAgentCodeConfig completed: {}", responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@PostMapping(value = APIConstants.SAVE)
	@Operation(summary = "This API is used to svae agent code")
	public ResponseEntity<ResponseDTO> saveAgentCodeConfig(HttpServletRequest request,
			@RequestBody AgentCodeConfigDto agentCodeConfigDto) {
		log.info("saveAgentCodeConfig started request: {}", agentCodeConfigDto);
		ResponseDTO responseDTO = agentCodeConfigService.saveAgentCodeConfig(request, agentCodeConfigDto);
		log.info("saveAgentCodeConfig completed: {}", responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@GetMapping(value = APIConstants.SEARCH)
	@Operation(summary = "This API is used to search by mobile/distibutor/agentCode")
	public ResponseEntity<ResponseDTO> searchAgentCodeConfig(HttpServletRequest request,
			@RequestParam AgentType agentType, @RequestParam(required = false) String searchText,
			@PageableDefault(page = 0, size = 100, sort = { "agentCode" }) Pageable pageable) {
		log.info("searchAgentCodeConfig started agentType: {}, searchText: {}", agentType, searchText);
		ResponseDTO responseDTO = agentCodeConfigService.searchAgentCodeConfig(request, agentType, searchText,
				pageable);
		log.info("searchAgentCodeConfig completed: {}", responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@DeleteMapping(APIConstants.AGENT_ID)
	@Operation(summary = "This API is used to delete agentCodeConfig")
	public ResponseEntity<ResponseDTO> deleteAgentCodeConfig(HttpServletRequest request, @PathVariable Long agentId) {
		log.info("deleteAgentCodeConfig started agentId: {}", agentId);
		ResponseDTO responseDTO = agentCodeConfigService.deleteAgentCodeConfig(request, agentId);
		log.info("deleteAgentCodeConfig completed: {}", responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@GetMapping(APIConstants.SAMPLE)
	@Operation(summary = "This API is used to download sample file for CUSTOMER/MERCHANT agent Code Config")
	public ResponseEntity<Object> downloadSampleAgentFile(HttpServletRequest request,
			@RequestParam AgentType agentType) {
		log.info("downloadSampleAgentFile started agentType: {}", agentType);
		String response = agentCodeConfigService.getSampleData(request, agentType);
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"sample.csv\"");
		if (response != null)
			return new ResponseEntity<>(response, headers, HttpStatus.OK);
		else
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	}

	@PostMapping(APIConstants.UPLOAD)
	@Operation(summary = "This API is used to upload a file to add agentCodeConfigs")
	public ResponseEntity<ResponseDTO> saveAgentCodeConfigsViaFile(HttpServletRequest request,
			@RequestParam AgentType agentType, @Valid @ModelAttribute UploadAgentCodeDto uploadAgentCodeDto) {
		log.info("saveAgentCodeConfigsViaFile started agentType: {}", agentType);
		ResponseDTO responseDTO = agentCodeConfigService.saveAgentCodeConfigsViaFile(request, agentType,
				uploadAgentCodeDto);
		log.info("saveAgentCodeConfigsViaFile completed: {}", responseDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to get agent details by agentCode")
	public ResponseEntity<ResponseDTO> fetchAgentDetails(HttpServletRequest request) {
		log.info("Fetching agent data");
		ResponseDTO responseDto = agentCodeConfigService.getAgentCodeConfigDetails(request);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

}
