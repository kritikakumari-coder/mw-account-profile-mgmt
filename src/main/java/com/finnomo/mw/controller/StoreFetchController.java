package com.finnomo.mw.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.constants.ResponseConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.StoreWalletDTO;
import com.finnomo.mw.service.StoreFetchServiceImpl;
import com.finnomo.mw.util.WebClientUtility;

import static com.finnomo.mw.constants.SwaggerConstants.SUCCESS_CODE;
import static com.finnomo.mw.constants.SwaggerConstants.FAILURE_CODE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = APIConstants.API_VERSIONING + APIConstants.STORE)
@Slf4j
public class StoreFetchController {

	@Autowired
	private StoreFetchServiceImpl storeFetchService;

	@Autowired
	private WebClientUtility webClientUtility;

	@GetMapping(value = APIConstants.SLASH + APIConstants.PATH_VARIABLE_ID, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "This API is used to fetch Store data")
	public ResponseEntity<ResponseDTO> fetchAgentData(HttpServletRequest request,
			@Schema(description = "This is store id field") @PathVariable Long id) {
		log.info("Fetching store data with id : {}", id);
		ResponseDTO responseDto = storeFetchService.fetchStoreById(id);
		return new ResponseEntity<>(responseDto, HttpStatus.OK);
	}

	@PostMapping(APIConstants.INFO)
	@Operation(summary = "This API is used to active customer count for dashboard")
	@ApiResponses(value = {
			@ApiResponse(responseCode = SUCCESS_CODE, description = ResponseConstant.SUCCESS_STATUS, content = {
					@Content(mediaType = APPLICATION_JSON_VALUE, schema = @Schema(implementation = ResponseDTO.class)) }),
			@ApiResponse(responseCode = FAILURE_CODE, description = ResponseConstant.FAILURE_STATUS, content = @Content) })
	public ResponseEntity<Object> getTotalFirstTimeAccess(HttpServletRequest request,
			@RequestBody StoreWalletDTO storeWalletDTO) {
		ResponseDTO responseDTO = webClientUtility.getDataFromCore(APIConstants.STORE + APIConstants.INFO,
				storeWalletDTO);
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

}
