package com.finnomo.mw.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentLevelDataDTO;
import com.finnomo.mw.dto.ClaimAccountDTO;
import com.finnomo.mw.dto.DelinkHistoryDTO;
import com.finnomo.mw.dto.RegulatoryRequestDTO;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UserDetailDTO;
import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.ModuleName;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.DelinkHistoryRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.Utility;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ClaimAccountServiceImpl implements ClaimAccountService {
	@Value("${mw.onboard.url}")
	private String uri;
	@Autowired
	WebClient.Builder webClientBuilder;
	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private MakerCheckerService makerCheckerService;

	@Autowired
	private DelinkHistoryRepository delinkHistoryRepository;

	@Autowired
	private UserDetailRepository userDetailRepository;
	@Autowired
	private CustomerAuthRepository customerAuthRepository;
	@Autowired
	private CustomerProfileService customerProfileService;
	@Autowired
	private RegulatoryService regulatoryService;

	@Autowired
	private LockingService lockingService;
	@Autowired
	private ResponseDTOBuilder responseDTOBuilder;

	@Override
	public ResponseDTO claimAccount(HttpServletRequest request, ClaimAccountDTO claimAccountDTO, String api) {

		log.info(ApplicationConstants.LOG_PREFIX + ", Inside claim account", api, null, null);
		ResponseDTO responseDTO = null;
		Long requestId = null;
		try {
			requestId = Utility.getRequestId(request);
			log.info(ApplicationConstants.LOG_PREFIX + ", Request log saved DTO : {}", api, requestId, null,
					claimAccountDTO);

			if (!ValidatorUtility.isValidMsisdn(claimAccountDTO.getUpdateMobileNo()))
				return responseDTOBuilder.build(ResponseCodeConstant.INVALID_MSISDN_CODE);

			UserDetailDTO userDetail = userDetailRepository.findFirstByEmailIgnoreCaseOrMobileAndUserTypeAndUserSubType(
					claimAccountDTO.getUpdateMobileNo(), claimAccountDTO.getUpdateMobileNo(),
					Utility.getUserType(request), Utility.getUserSubType(request));

			if (userDetail != null)
				return responseDTOBuilder.build(ResponseCodeConstant.MOBILE_LINKED_TO_OTHER_ACCOUNT);
			CustomerAuth auth = null;
//			CustomerAuth auth = customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId());
//
//			if (auth != null)
//				return responseDTOBuilder.build(ResponseCodeConstant.MOBILE_LINKED_TO_OTHER_ACCOUNT);

			DelinkHistoryDTO delinkHistory = delinkHistoryRepository
					.findFirstByNewMobileOrderByIdDesc(claimAccountDTO.getMobile());
			if (delinkHistory == null)
				return responseDTOBuilder.build(ResponseCodeConstant.FAILURE_CODE);

			responseDTO = customerProfileService.findFirstProfileByCustomerId(requestId, delinkHistory.getCustomerId());
			if (responseDTO.getStatusCode() != ResponseCodeConstant.SUCCESS_CODE)
				return responseDTO;

			CustomerProfile profile = (CustomerProfile) responseDTO.getData();
			log.info(ApplicationConstants.LOG_PREFIX + LoggerConstants.PROFILE_INSTANCE, api, requestId,
					profile.getCustomerId());

			if (!profile.getResidentId().equalsIgnoreCase(claimAccountDTO.getRid()))
				return ResponseDTO.builder().statusCode(ResponseCodeConstant.INVALID_RID_CODE)
						.data(new Object[] { claimAccountDTO.getRid() }).build();

			AgentLevelDataDTO agentLevelData = AgentLevelDataDTO.builder().build();
			agentLevelData = makerCheckerService.createMakerAgent(claimAccountDTO, agentLevelData);
			claimAccountDTO.setAgentLevelDataId(agentLevelData.getAgentLevelId());

			// VerifyQIDAndMobile at PPQ
			responseDTO = webClientBuilder.build().post().uri(uri, claimAccountDTO.getRid()).bodyValue(agentLevelData)
					.retrieve().bodyToMono(ResponseDTO.class).block();

			if (responseDTO == null || (responseDTO.getStatusCode() != ResponseCodeConstant.SUCCESS_CODE))
				return responseDTO;

			UserDetail userDetailData = userDetailRepository.findFirstByCustomerId(profile.getCustomerId());
			auth = customerAuthRepository.findByUserDetailId(userDetailData.getUserDetailId());
			log.info(ApplicationConstants.LOG_PREFIX + LoggerConstants.AUTH_INSTANCE, api, requestId,
					profile.getCustomerId(), auth);
			Map<String, Object> profileMap = new HashMap<>();
			profileMap.put(ApplicationConstants.MOBILE, claimAccountDTO.getUpdateMobileNo());
			lockingService.unlockByEvent(requestId, profile.getCustomerId(), LockEventType.DELINKED_UNLOCK);
			Map<String, Object> delinkMap = new HashMap<>();
			delinkMap.put(ApplicationConstants.NEW_MOBILE, claimAccountDTO.getUpdateMobileNo());
			delinkMap.put(ApplicationConstants.IS_CLAIMED, true);
			delinkHistoryRepository.update(delinkMap, delinkHistory);
			Map<String, Object> authMap = new HashMap<>();
			authMap.put(ApplicationConstants.IS_PASSWORD_TEMPORARY, true);
			Map<String, Object> userDetailMap = new HashMap<>();
			userDetailMap.put(ApplicationConstants.MOBILE, claimAccountDTO.getUpdateMobileNo());
			customerProfileRepository.update(profileMap, profile);
			customerAuthRepository.update(authMap, auth);
			userDetailRepository.update(userDetailMap, userDetailData);

			RegulatoryRequestDTO qcbRequest = regulatoryService.recordQcbRequestDetails(requestId,
					ModuleName.CLAIM_ACCOUNT.name(), ActionType.REGISTRATION, profile.getCustomerId(), null,
					claimAccountDTO);
			regulatoryService.processQCBRegistrationRequest(requestId, Channel.WEB, qcbRequest);

			return responseDTOBuilder.build(ResponseCodeConstant.CLAIM_SUCCESS_CODE);
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + ",  Error while claiming account : {}", api, requestId, null,
					e.getMessage());
			return responseDTOBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

}
