package com.finnomo.mw.service;

import java.sql.Timestamp;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchLockStatusDTO;
import com.finnomo.mw.enums.AmlDisplayStatus;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.LockStatusMapping;
import com.finnomo.mw.model.LockStatusMapping.LockStatusMapType;
import com.finnomo.mw.model.MWLockingGrid;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.LockStatusMappingRespository;
import com.finnomo.mw.repo.MWLockingGridRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SearchLockStatusServiceImpl implements SearchLockStatusService{
	
	@Value("${dormant.acct.day.count}")
	private Integer dormantAccDayCount;
	
	@Autowired
	private CustomerProfileRepository customerProfileRepository;
	@Autowired
	private CustomerKycRepository customerKycRepository;
	@Autowired
	private ResponseDTOBuilder responseDtoBuilder;
	@Autowired
	private LockStatusMappingRespository lockStatusMappingRespository;
	@Autowired
	private ModelMapper modelmapper;
	@Autowired
	private CustomerAuthRepository customerAuthRepository;
	@Autowired
	private UserDetailRepository userDetailRepository;
	@Autowired
	private MWLockingGridRepository mwLocGridRepository;
	
	@Override
	public ResponseDTO searchUserLockStatus(HttpServletRequest request,
			@Valid SearchLockStatusDTO searchLockStatusDto) {
		
		CustomerProfile profile = null;
		try {
			if(StringUtils.isNotBlank(searchLockStatusDto.getMobile())) {
				log.info("searching is based on mobile : {}", searchLockStatusDto.getMobile());
				profile = customerProfileRepository.findByMobile(searchLockStatusDto.getMobile());
			} else if(StringUtils.isNotBlank(searchLockStatusDto.getCustomerId())) {
				profile = customerProfileRepository.findByCustomerId(Long.parseLong(searchLockStatusDto.getCustomerId()));
			}
		
			if(profile == null) {
				log.info("No profiles exists for Request: {}", searchLockStatusDto);
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			
			return searchLockStatus(profile, searchLockStatusDto);
			
		} catch (Exception e) {
			return null;
		}
	}

	private ResponseDTO searchLockStatus(CustomerProfile profile, @Valid SearchLockStatusDTO searchLockStatusDto) {
		
		try {
			
			LockStatusMapping lockStatusMap = null;
			SearchLockStatusDTO lockStatusDetails = null;
			
			ValidatorUtility.isNotNull(profile.getUserSubType(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if (UserSubType.LEAD.equals(profile.getUserSubType())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE1);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  profile.getUserSubType());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			CustomerKyc userKyc = customerKycRepository
					.findFirstByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());
			if (userKyc == null) {
				log.info("No kyc exists for Request: {}", profile);
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}

			ValidatorUtility.isNotNull(profile.getResidentIdType(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if (ResidentIdType.QID.equals(profile.getResidentIdType())) {
				Long daysCount = DateUtility.getidExpiringDays(userKyc.getRidExpiryDate());
				if(0 > daysCount  && daysCount >= -30) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE2);
				} else if(daysCount < -30) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE3);
				}
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  profile.getResidentIdType());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			UserDetail userDetail = userDetailRepository.findFirstByCustomerId(profile.getCustomerId());
			if(userDetail == null) {
				log.info("No detail exists for Request: {}", profile.getCustomerId());
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			CustomerAuth userAuth = customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId());
			if(userAuth == null) {
				log.info("No Auth exists for Request: {}", userDetail.getUserDetailId());
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			
			ValidatorUtility.isNotNull(userAuth.getTempLockCounter(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if( userAuth.getTempLockCounter() >= 3 && userAuth.getTempLockCounter() < 9) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE4);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  userAuth.getTempLockCounter());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if ( userAuth.getTempLockCounter() != null && userAuth.getTempLockCounter() >= 9) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE5);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  userAuth.getTempLockCounter());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			Timestamp dormiatLastLoginBeforeThis = DateUtility.getTimeStampFromDayCount(-dormantAccDayCount);
			if(userAuth.getCustomerLastLoginDateTime().before(dormiatLastLoginBeforeThis)) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE6);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  userAuth.getCustomerLastLoginDateTime());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			ValidatorUtility.isNotNull(profile.getMobile(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if( profile.getMobile().contains("D")) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE7);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  profile.getMobile().contains("D"));
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			ValidatorUtility.isNotNull(profile.getIsDeleted(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if( Boolean.TRUE.equals(profile.getIsDeleted())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE8);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  profile.getIsDeleted());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			ValidatorUtility.isNotNull(profile.getAmlDisplayStatus(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if( AmlDisplayStatus.PENDING.equals(profile.getAmlDisplayStatus())) {
				
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE9);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  profile.getAmlDisplayStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if(AmlDisplayStatus.FAILED.equals(profile.getAmlDisplayStatus())) {
				
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE10);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  profile.getAmlDisplayStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			ValidatorUtility.isNotNull(userKyc.getKycStatus(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if(KycStatus.PENDING.equals(userKyc.getKycStatus())) {
				
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE11);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  userKyc.getKycStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if (KycStatus.FAILURE.equals(userKyc.getKycStatus())) {	
				
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE12);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  userKyc.getKycStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			ValidatorUtility.isNotNull(profile.getResidentIdType(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if(ResidentIdType.PASSPORT.equals(profile.getResidentIdType())) {
				Long daysCount = DateUtility.getidExpiringDays(userKyc.getRidExpiryDate());
				if(daysCount < 30) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE14);
				} else {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE15);
				}
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  profile.getResidentIdType() + daysCount.toString());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			MWLockingGrid userLockGridStatus = mwLocGridRepository.findFirstByCustomerId(profile.getCustomerId());
			if(userLockGridStatus == null) {
				log.info("No mwLockingGrid exists for Request: {}", profile.getCustomerId());
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			
			ValidatorUtility.isNotNull(userLockGridStatus.getLockEventType(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if(LockEventType.FRD_LOCK.equals(userLockGridStatus.getLockEventType())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE16);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  userLockGridStatus.getLockEventType());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			if(LockEventType.TXN_LOCK.equals(userLockGridStatus.getLockEventType())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE17);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  userLockGridStatus.getLockEventType());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			if(LockEventType.FRD_TXN_LOCK.equals(userLockGridStatus.getLockEventType())) { 				
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE18);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  userLockGridStatus.getLockEventType());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			if(LockEventType.PERM_BLACKLIST.equals(userLockGridStatus.getLockEventType())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE19);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  userLockGridStatus.getLockEventType());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
			ValidatorUtility.isNotNull(profile.getQcbStatus(), ResponseCodeConstant.NO_DATA_FOUND_CODE);
			if(ThirdPartyStatus.PENDING.toString().equals(profile.getQcbStatus())) {
				
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE20);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  profile.getQcbStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if(ThirdPartyStatus.REJECT.toString().equals(profile.getQcbStatus())) {
				
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE21);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());
				
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,  profile.getQcbStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			
		} catch (Exception e) {
			log.info("Exception while searching LockStatus, ERROR : {} for the searchLockStatusDto : {} request",
					searchLockStatusDto.getCustomerId(), e.getMessage());
			return responseDtoBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}

		return null;
	}

}
