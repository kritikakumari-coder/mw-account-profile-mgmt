package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AgentDetailDownloadService {
	
	@Autowired
	private AgentDetailRepository agentDetailRepository;

	public ResponseDTO getAllAgentsReportList(HttpServletRequest request, FetchDto fetchDto) {

		Long requestId = Utility.getRequestId(request);
		FetchMasterDataObject fetchMasterDataObject = new FetchMasterDataObject();
		List<AgentDetail> agentDetailList = new ArrayList<>();
		try {
			requestId = Utility.getRequestId(request);
			String customerId = fetchDto.getOrganizationId();
			log.info("Fetching agent details for requestId : {}, org id : {}, and searchText : {}", requestId,
					customerId, fetchDto.getSearchText());
			agentDetailList = agentDetailRepository.findAgentReportList(request, fetchDto);
			log.info("agent list size recieved:{}", agentDetailList.size());

			if (agentDetailList.isEmpty()) {
				ResponseDTO.builder().statusCode(ResponseCodeConstant.NO_DATA_FOUND_CODE)
						.message(ApplicationConstants.NO_DATA_FOUND).build();
			}

			fetchMasterDataObject.setAgentDetail(agentDetailList);

			return ResponseDTO.builder().data(fetchMasterDataObject).statusCode(ResponseCodeConstant.SUCCESS_CODE)
					.message(ApplicationConstants.SUCCESS).build();

		} catch (Exception e) {
			log.error("Exception occured in fetching all agents for download :{}", ExceptionUtils.getStackTrace(e));
			return ResponseDTO.builder().data(null).statusCode(ResponseCodeConstant.EXCEPTION_CODE).build();
		} finally {

		}

	}

}
