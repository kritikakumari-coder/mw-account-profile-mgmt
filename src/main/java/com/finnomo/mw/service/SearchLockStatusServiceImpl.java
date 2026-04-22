package com.finnomo.mw.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.EcrRegistration;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.SearchLockStatusDTO;
import com.finnomo.mw.enums.AmlDisplayStatus;
import com.finnomo.mw.enums.EcrStatus;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.enums.WalletStatus;
import com.finnomo.mw.model.AgentDetail;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerWallet;
import com.finnomo.mw.model.LockStatusMapping;
import com.finnomo.mw.model.LockStatusMapping.LockStatusMapType;
import com.finnomo.mw.model.LockingGrid;
import com.finnomo.mw.model.LockingGrid.KYCLock;
import com.finnomo.mw.model.LockingGrid.ProfileLock;
import com.finnomo.mw.model.LockingGrid.TransactionLock;
import com.finnomo.mw.model.TransactionConfiguration;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.CustomerWalletRepository;
import com.finnomo.mw.repo.LockStatusMappingRespository;
import com.finnomo.mw.repo.LockingGridRepository;
import com.finnomo.mw.repo.TransactionConfigurationRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.ResponseDTOBuilder;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SearchLockStatusServiceImpl implements SearchLockStatusService {

	@Value("${dormant.acct.day.count}")
	private Integer dormantAccDayCount;
	@Value("${cr.kyc.grace.period}")
	private Integer crKycGracePeriod;
	@Value("${passport.kyc.grace.period}")
	private Integer passportKycGracePeriod;
	@Value("${gccid.kyc.grace.period}")
	private Integer gccidKycGracePeriod;
	@Value("${qid.kyc.grace.period}")
	private Integer qidKycGracePeriod;
	@Value("${registration.url}")
	private String registrationUrl;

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
	private AgentDetailRepository agentDetailRepository;
	@Autowired
	private CustomerWalletRepository customerWalletRepository;
	@Autowired
	private LockingGridRepository lockingGridRepository;

	@Autowired
	private TransactionConfigurationRepository transactionConfigurationRepository;
	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private ObjectMapper objectMapper;

	@Override
	public ResponseDTO searchUserLockStatus(HttpServletRequest request,
			@Valid SearchLockStatusDTO searchLockStatusDto) {

		CustomerProfile profile = null;
		AgentDetail agent = null;

		try {
			if (StringUtils.isNotBlank(searchLockStatusDto.getCustomerId())) {
				profile = customerProfileRepository.findByCustomerId(searchLockStatusDto.getCustomerId());

			} else if (StringUtils.isNotBlank(searchLockStatusDto.getMobile())
					&& StringUtils.isNotBlank(searchLockStatusDto.getUserType())) {
				if (UserType.AGENT.toString().equalsIgnoreCase(searchLockStatusDto.getUserType())) {

					log.info("searching is based on mobile : {} for the userType : {}", searchLockStatusDto.getMobile(),
							searchLockStatusDto.getUserType());
					agent = agentDetailRepository.findByMobile(searchLockStatusDto.getMobile());

					if (agent == null) {
						log.info("No agent profiles exists for Request: {}", searchLockStatusDto);
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					}

					return searchLockStatusForAgent(agent, searchLockStatusDto);

				}
			} else {
				log.info("customerId or else mobile with userType required, thus not a valid request! Request: {}",
						searchLockStatusDto);
				return responseDtoBuilder.build(ResponseCodeConstant.INVALID_REQUEST_CODE);
			}

			if (profile == null) {
				log.info("No profiles exists for Request: {}", searchLockStatusDto);
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}

			if (UserType.ORGANIZATION.equals(profile.getUserType())) {

				log.info("lockSearchForOrganization method callng in process!!");
				return searchLockStatusForOrg(profile, searchLockStatusDto);
			} else if (UserType.STORE.equals(profile.getUserType())) {

				log.info("lockSearchForStore method callng in process!!");
				return searchLockStatusForStore(profile, searchLockStatusDto);
			}

			return searchLockStatus(profile, searchLockStatusDto);

		} catch (Exception e) {
			log.info("Exception while fetching profile for searchUserLockStatus, ERROR : {}", e.getMessage());
			return responseDtoBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
	}

	private ResponseDTO searchLockStatus(CustomerProfile profile, @Valid SearchLockStatusDTO searchLockStatusDto) {

		LockStatusMapping lockStatusMap = null;
		boolean skipKycExpiry = false;
		SearchLockStatusDTO lockStatusDetails = new SearchLockStatusDTO();
		try {

			log.info("searchLockStatus method started!! Data ->> Request : {}, Profile : {}", searchLockStatusDto,
					profile);

			if (profile.getUserSubType() == null) {
				log.info("No profiles exists for Request: {}", searchLockStatusDto);
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}

			if (profile.getIsDeleted() != null && Boolean.TRUE.equals(profile.getIsDeleted())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE8);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, profile.getIsDeleted());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			// pdd 76
			EcrRegistration ecrRegistration = fetchEcrRegistration(profile.getCustomerId());
			if (ecrRegistration != null && EcrStatus.PROV_KYC_PENDING.equals(ecrRegistration.getStatus())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE50);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, profile.getIsDeleted());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			if (Boolean.FALSE.equals(profile.getIsDeleted()) && UserSubType.LEAD.equals(profile.getUserSubType())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE1);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, profile.getUserSubType());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			if (profile.getCustomerId() == null) {
				log.info("No profile exist for Request: {}", profile.getCustomerId());
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			UserDetail userDetail = userDetailRepository.findFirstByCustomerId(profile.getCustomerId());
			log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, userDetail);
			if (userDetail == null) {
				log.info("No detail exists for Request: {}", profile.getCustomerId());
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}
			CustomerAuth userAuth = customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId());
			log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, userAuth);
			if (userAuth == null) {
				log.info("No Auth exists for Request: {}", userDetail.getUserDetailId());
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}

			// pdd69
			// Timestamp dormiatLastLoginBeforeThis =
			// DateUtility.getTimeStampFromDayCount(-dormantAccDayCount);
			// log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG,
			// dormiatLastLoginBeforeThis);
			log.info("userAuth : {}", userAuth);
			if ("DORMIAT".equalsIgnoreCase(userAuth.getAccountLockType())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE6);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
						userAuth.getCustomerLastLoginDateTime());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			CustomerKyc userKyc = customerKycRepository
					.findByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());
			log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, userKyc);
			if (userKyc == null) {
				log.info("No kyc exists for Request: {}", profile);
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}

			if (Boolean.FALSE.equals(profile.getIsDeleted()) && UserType.CUSTOMER.equals(profile.getUserType())) {

				TransactionConfiguration transactionConfiguration = transactionConfigurationRepository
						.findFirstByCustomerID(profile.getCustomerId());
				if (!ObjectUtils.isEmpty(transactionConfiguration))
					skipKycExpiry = true;
			}
			log.info("skipKycExpiry : {} for SUSPENDED Customers : {}", skipKycExpiry, profile.getCustomerId());
			if (Boolean.FALSE.equals(profile.getIsDeleted()) && profile.getResidentIdType() != null
					&& ResidentIdType.PASSPORT.equals(profile.getResidentIdType())) {
				Long daysCount = null;
				if (profile.getPassPortExpiryDate() != null) {
					daysCount = DateUtility.getidExpiringDays(userKyc.getRidExpiryDate());

				}
				if (!skipKycExpiry) {
					if ((daysCount != null && (0 > daysCount && daysCount >= -passportKycGracePeriod))) {
						lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE14);
						if (lockStatusMap == null)
							return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
						lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
						lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
						lockStatusDetails.setMobile(profile.getMobile());

						log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
								profile.getResidentIdType() + daysCount.toString());
						if (!lockStatusMap.getAccountStatus().equals(ProfileLock.ACTIVE.name()))
							return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);

					} else if (daysCount != null && daysCount < -passportKycGracePeriod) {
						lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE15);
						if (lockStatusMap == null)
							return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
						lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
						lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
						lockStatusDetails.setMobile(profile.getMobile());

						log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
								profile.getResidentIdType() + daysCount.toString());
						return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
					}
				}
			}

			if (Boolean.FALSE.equals(profile.getIsDeleted()) && profile.getResidentIdType() != null
					&& userKyc.getRidExpiryDate() != null && (ResidentIdType.QID.equals(profile.getResidentIdType())
							|| ResidentIdType.GCCID.equals(profile.getResidentIdType()))) {
				Long daysCount = null;
				if (userKyc.getRidExpiryDate() != null) {
					daysCount = DateUtility.getidExpiringDays(userKyc.getRidExpiryDate());
				}
				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, daysCount);

				if (!skipKycExpiry) {
					if (daysCount != null && ((0 > daysCount && daysCount >= -qidKycGracePeriod)
							|| (0 > daysCount && daysCount >= -gccidKycGracePeriod))) {
						lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE2);
						if (lockStatusMap == null)
							return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);

						lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
						lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
						lockStatusDetails.setMobile(profile.getMobile());

						log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
								profile.getResidentIdType());
						if (!lockStatusMap.getAccountStatus().equals(ProfileLock.ACTIVE.name()))
							return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);

					} else if (daysCount != null
							&& ((daysCount < -qidKycGracePeriod) || (daysCount < -gccidKycGracePeriod))) {
						lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE3);
						if (lockStatusMap == null)
							return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
						lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
						lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
						lockStatusDetails.setMobile(profile.getMobile());

						log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
								profile.getResidentIdType());
						return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
					}
				}
			}

			log.info("Calling of LockingGrid initialized for the customerId : {} for Org!!", profile.getCustomerId());
			LockingGrid userLockGridStatus = lockingGridRepository.findFirstByCustomerId(profile.getCustomerId());
			log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, userLockGridStatus);
			if (Boolean.FALSE.equals(profile.getIsDeleted())) {
				if (userAuth.getAccountLockType() != null
						&& ApplicationConstants.TEMPORARY_LOCK_TYPE.equals(userAuth.getAccountLockType())) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE4);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
					lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
					lockStatusDetails.setMobile(profile.getMobile());

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userAuth.getTempLockCounter());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}

				if (userLockGridStatus != null && userLockGridStatus.getLockEventType() != null
						&& LockEventType.PERM_BLACKLIST.equals(userLockGridStatus.getLockEventType())) {
					log.info("Checking Permanent Blacklist lock for customer userType!");
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE19);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
					lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
					lockStatusDetails.setMobile(profile.getMobile());

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userLockGridStatus.getLockEventType());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}

				if (userLockGridStatus != null && userLockGridStatus.getLockEventType() != null
						&& LockEventType.FRD_LOCK.equals(userLockGridStatus.getLockEventType())) {
					log.info("Checking Fraud lock for customer userType!");
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE16);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
					lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
					lockStatusDetails.setMobile(profile.getMobile());

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userLockGridStatus.getLockEventType());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}

				if (userAuth.getAccountLockType() != null
						&& ApplicationConstants.PERMANENT_LOCK_TYPE.equals(userAuth.getAccountLockType())) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE5);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
					lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
					lockStatusDetails.setMobile(profile.getMobile());

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userAuth.getTempLockCounter());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}

				if (profile.getMobile() != null && profile.getMobile().contains("D")) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE7);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
					lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
					lockStatusDetails.setMobile(profile.getMobile());

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							profile.getMobile().contains("D"));
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}
			}

			if (profile.getQcbStatus() != null && ThirdPartyStatus.PENDING.toString().equals(profile.getQcbStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE20);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, profile.getQcbStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if (profile.getQcbStatus() != null
					&& (ThirdPartyStatus.REJECT.toString().equals(profile.getQcbStatus())
							|| ThirdPartyStatus.FAILED.toString().equals(profile.getQcbStatus()))) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE21);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, profile.getQcbStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			if (profile.getAmlDisplayStatus() != null
					&& AmlDisplayStatus.PENDING.equals(profile.getAmlDisplayStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE9);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
						profile.getAmlDisplayStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if (profile.getAmlDisplayStatus() != null
					&& AmlDisplayStatus.FAILED.equals(profile.getAmlDisplayStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE10);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
						profile.getAmlDisplayStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			if (userKyc.getKycStatus() != null && KycStatus.PENDING.equals(userKyc.getKycStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE11);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, userKyc.getKycStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if (userKyc.getKycStatus() != null && KycStatus.FAILURE.equals(userKyc.getKycStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE12);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
				lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
				lockStatusDetails.setMobile(profile.getMobile());

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, userKyc.getKycStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			if (userLockGridStatus != null) {
				log.info("userLockGridStatus: {}, found for the request : {}", lockStatusDetails,
						profile.getCustomerId());
				log.info("Checking Transaction Lock OR Fraud Transaction Lock!!");
				if (LockEventType.TXN_LOCK.equals(userLockGridStatus.getLockEventType())) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE17);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
					lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
					lockStatusDetails.setMobile(profile.getMobile());

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userLockGridStatus.getLockEventType());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}

				if (LockEventType.FRD_TXN_LOCK.equals(userLockGridStatus.getLockEventType())) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE18);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
					lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
					lockStatusDetails.setMobile(profile.getMobile());

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userLockGridStatus.getLockEventType());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}
			}
			log.info("searchLockStatus method completed!");

		} catch (Exception e) {
			log.info("Exception while searching LockStatus, ERROR : {} for the searchLockStatusDto : {} request",
					searchLockStatusDto.getCustomerId(), e.getMessage());
			return responseDtoBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}
		log.info("Finally retun with not found any failure condition ... ");
		lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
		lockStatusDetails.setMobile(profile.getMobile());
		lockStatusDetails.setKycStatus(KYCLock.ACTIVE.toString());
		lockStatusDetails.setAccountStatus(ProfileLock.ACTIVE.toString());
		lockStatusDetails.setTransactionStatus(
				skipKycExpiry ? TransactionLock.TEMP_UNLOCK.name() : TransactionLock.UNLOCK.toString());
		return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
	}

	public EcrRegistration fetchEcrRegistration(Long customerId) {
		try {

			String url = registrationUrl + APIConstants.ECR_REGISTRATION + "?customerId=" + customerId;
			log.info("URL: {}", url);

			ResponseEntity<ResponseDTO> fetchEcrRegistrationResponse = restTemplate.getForEntity(url,
					ResponseDTO.class);
			log.info("fetchEcrRegistrationResponse response: {}", fetchEcrRegistrationResponse);
			if (fetchEcrRegistrationResponse == null || fetchEcrRegistrationResponse.getBody() == null
					|| fetchEcrRegistrationResponse.getBody().getStatusCode() != ResponseCodeConstant.SUCCESS_CODE) {
				return null;
			}
			EcrRegistration ecrRegistration = objectMapper
					.convertValue(fetchEcrRegistrationResponse.getBody().getData(), EcrRegistration.class);
			log.info("ecrRegistration: {}", ecrRegistration);
			return ecrRegistration;

		} catch (Exception e) {
			log.error("Exception in getting ECR registration: {}", ExceptionUtils.getStackTrace(e));
			return null;
		}
	}

	private ResponseDTO searchLockStatusForOrg(CustomerProfile profile,
			@Valid SearchLockStatusDTO searchLockStatusDto) {

		LockStatusMapping lockStatusMap = null;
		SearchLockStatusDTO lockStatusDetails = new SearchLockStatusDTO();
		log.info("searchLockStatusForOrg method started!! Data ->> Request : {}, OrgProfile : {}", searchLockStatusDto,
				profile);

		try {

			if (profile.getIsDeleted() != null && Boolean.TRUE.equals(profile.getIsDeleted())) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE26);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, profile.getIsDeleted());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			if (profile.getCustomerId() == null) {
				log.info("No profile exist for Request: {}", profile.getCustomerId());
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}

			CustomerKyc orgKyc = customerKycRepository
					.findByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());
			if (orgKyc == null) {
				log.info("No kyc exists for Request: {}", profile);
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}

			log.info("Organization kyc in fc_kyc found for request : {}", profile.getCustomerId());

			if (profile.getQcbStatus() != null && ThirdPartyStatus.PENDING.toString().equals(profile.getQcbStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE31);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, profile.getQcbStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if (profile.getQcbStatus() != null
					&& (ThirdPartyStatus.REJECT.toString().equals(profile.getQcbStatus())
							|| ThirdPartyStatus.FAILED.toString().equals(profile.getQcbStatus()))) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE32);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, profile.getQcbStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			if (profile.getAmlDisplayStatus() != null
					&& AmlDisplayStatus.PENDING.equals(profile.getAmlDisplayStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE33);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
						profile.getAmlDisplayStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if (profile.getAmlDisplayStatus() != null
					&& AmlDisplayStatus.FAILED.equals(profile.getAmlDisplayStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE34);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
						profile.getAmlDisplayStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			// pdd69
			List<LockingGrid> dormantLockingGridList = lockingGridRepository
					.findAllByCustomerIdAndLockEventType(profile.getCustomerId(), LockEventType.DORMIAT);
			log.info("dormantLockingGridList size : {}", dormantLockingGridList.size());
			if (CollectionUtils.isNotEmpty(dormantLockingGridList)) {
				log.info("dormant locking grid found for customer id : {}", profile.getCustomerId());
				lockStatusMap = lockStatusMappingRespository
						.findByTypeStatus(LockStatusMapType.TYPE47);
				log.info("Inside dormant lock type check. lockStatusMap: {}", lockStatusMap);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
						LockEventType.DORMIAT.name());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}
			// check suspended before kyc
			Long crExpDaysCount = null;
			if (Boolean.FALSE.equals(profile.getIsDeleted()) && orgKyc.getRidExpiryDate() != null) {
				crExpDaysCount = DateUtility.getidExpiringDays(orgKyc.getRidExpiryDate());
				if (crExpDaysCount < -crKycGracePeriod) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE24);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							orgKyc.getRidExpiryDate());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}
			}

			if (orgKyc.getKycStatus() != null && KycStatus.PENDING.equals(orgKyc.getKycStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE35);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, orgKyc.getKycStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			} else if (orgKyc.getKycStatus() != null && KycStatus.FAILURE.equals(orgKyc.getKycStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE36);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, orgKyc.getKycStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			if (Boolean.FALSE.equals(profile.getIsDeleted()) && orgKyc.getRidExpiryDate() != null) {
				crExpDaysCount = DateUtility.getidExpiringDays(orgKyc.getRidExpiryDate());

				if (0 > crExpDaysCount && crExpDaysCount >= -crKycGracePeriod) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE23);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							orgKyc.getRidExpiryDate());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);

				}
			}

			// user details and auth check not required for organization. Its only related
			// to agents and customers.

			// UserDetail userDetail =
			// userDetailRepository.findFirstByCustomerId(profile.getCustomerId());
			// if(userDetail == null) {
			// log.info("No detail exists for Request: {}", profile.getCustomerId());
			// return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			// }
			// CustomerAuth userAuth =
			// customerAuthRepository.findByUserDetailId(userDetail.getUserDetailId());
			// if(userAuth == null) {
			// log.info("No Auth exists for Request: {}", userDetail.getUserDetailId());
			// return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			// }

			log.info("Calling of LockingGrid initialized for the customerId : {} for Org!!", profile.getCustomerId());
			LockingGrid userLockGridStatus = lockingGridRepository.findFirstByCustomerId(profile.getCustomerId());

			if (Boolean.FALSE.equals(profile.getIsDeleted())) {

				// user details and auth check not required for organization. Its only related
				// to agents and customers.
				// if (userAuth.getAccountLockType() != null
				// &&
				// ApplicationConstants.TEMPORARY_LOCK_TYPE.equals(userAuth.getAccountLockType()))
				// {
				// lockStatusMap =
				// lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE48);
				// if(lockStatusMap == null) return
				// responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				// lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				// log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
				// userAuth.getTempLockCounter());
				// return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE,
				// lockStatusDetails);
				// }

				if (userLockGridStatus != null && userLockGridStatus.getLockEventType() != null
						&& LockEventType.PERM_BLACKLIST.equals(userLockGridStatus.getLockEventType())) {
					log.info("Checking Permanent Blacklist lock for Org userType!");
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE30);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userLockGridStatus.getLockEventType());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}

				if (userLockGridStatus != null && userLockGridStatus.getLockEventType() != null
						&& LockEventType.FRD_LOCK.equals(userLockGridStatus.getLockEventType())) {
					log.info("Checking Fraud lock for Org userType!");
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE27);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userLockGridStatus.getLockEventType());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}

				// check perm lock and dormant lock types from locking grid
				if (userLockGridStatus != null && userLockGridStatus.getLockEventType() != null
						&& (LockEventType.PERM_LOCK.equals(userLockGridStatus.getLockEventType())
								|| LockEventType.DORMIAT.equals(userLockGridStatus.getLockEventType()))) {

					LockEventType lockType = userLockGridStatus.getLockEventType();
					log.info("Checking permanent and dormant locks for Org profile: {}. Current lock type is : {}",
							profile, lockType);

					lockStatusMap = lockStatusMappingRespository
							.findByTypeStatus(LockEventType.PERM_LOCK.equals(lockType) ? LockStatusMapType.TYPE49
									: LockStatusMapType.TYPE47);
					log.info("Inside perm lock and dormant lock type check. lockStatusMap: {}", lockStatusMap);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userLockGridStatus.getLockEventType());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}

				// user details and auth check not required for organization. Its only related
				// to agents and customers.
				// if (userAuth.getAccountLockType() != null
				// &&
				// ApplicationConstants.PERMANENT_LOCK_TYPE.equals(userAuth.getAccountLockType()))
				// {
				// lockStatusMap =
				// lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE49);
				// if(lockStatusMap == null) return
				// responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				// lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				// log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
				// userAuth.getTempLockCounter());
				// return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE,
				// lockStatusDetails);
				// }

				// Timestamp dormiatLastLoginBeforeThis =
				// DateUtility.getTimeStampFromDayCount(-dormantAccDayCount);
				// if (userAuth.getCustomerLastLoginDateTime() != null
				// &&
				// userAuth.getCustomerLastLoginDateTime().before(dormiatLastLoginBeforeThis)) {
				// lockStatusMap =
				// lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE47);
				// if(lockStatusMap == null) return
				// responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				// lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				// log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
				// userAuth.getCustomerLastLoginDateTime());
				// return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE,
				// lockStatusDetails);
				// }
			}

			if (userLockGridStatus != null && userLockGridStatus.getLockEventType() != null) {
				log.info("userLockGridStatus: {}, found for the request : {}", lockStatusDetails,
						profile.getCustomerId());

				if (LockEventType.TXN_LOCK.equals(userLockGridStatus.getLockEventType())) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE28);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userLockGridStatus.getLockEventType());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}

				if (LockEventType.FRD_TXN_LOCK.equals(userLockGridStatus.getLockEventType())) {
					lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE29);
					if (lockStatusMap == null)
						return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
					lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

					log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails,
							userLockGridStatus.getLockEventType());
					return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
				}
			}

			CustomerWallet orgWallet = customerWalletRepository.findByCustomerId(profile.getCustomerId());
			if (orgWallet == null) {
				log.info("No Organization Detail exists for Request: {}", profile.getCustomerId());
				return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
			}

			log.info("Wallet details in fc_wallet found for request : {}", profile.getCustomerId());
			if (orgWallet.getWalletStatus() != null && WalletStatus.ACTIVE.equals(orgWallet.getWalletStatus())) {

				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE22);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, profile.getQcbStatus());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			if (crExpDaysCount != null && crExpDaysCount > 0) {
				lockStatusMap = lockStatusMappingRespository.findByTypeStatus(LockStatusMapType.TYPE25);
				if (lockStatusMap == null)
					return responseDtoBuilder.build(ResponseCodeConstant.NO_DATA_FOUND_CODE);
				lockStatusDetails = searchLockStatusMapResponseBuild(profile, lockStatusMap);

				log.info(ApplicationConstants.LOCK_STATUS_MAPPING_LOG, lockStatusDetails, orgKyc.getRidExpiryDate());
				return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
			}

			log.info("searchLockStatusForOrg method completed!");
		} catch (Exception e) {
			log.info("Exception while searching LockStatus, ERROR : {} for the searchLockStatusForOrg : {} request",
					e.getMessage(), searchLockStatusDto.getCustomerId());
			return responseDtoBuilder.build(ResponseCodeConstant.EXCEPTION_CODE);
		}

		lockStatusDetails.setCustomerId(profile.getCustomerId().toString());
		lockStatusDetails.setMobile(profile.getMobile());
		lockStatusDetails.setKycStatus(KYCLock.ACTIVE.toString());
		lockStatusDetails.setAccountStatus(ProfileLock.ACTIVE.toString());
		lockStatusDetails.setTransactionStatus(TransactionLock.UNLOCK.toString());

		return responseDtoBuilder.build(ResponseCodeConstant.SUCCESS_CODE, lockStatusDetails);
	}

	private SearchLockStatusDTO searchLockStatusMapResponseBuild(CustomerProfile profile,
			LockStatusMapping lockStatusMap) {

		log.info("searchLockStatusMapResponseBuild started!!");
		SearchLockStatusDTO lockStatusDto = modelmapper.map(lockStatusMap, SearchLockStatusDTO.class);
		lockStatusDto.setCustomerId(profile.getCustomerId().toString());
		lockStatusDto.setMobile(profile.getMobile());

		log.info("searchLockStatusMapResponseBuild completed!!");
		return lockStatusDto;
	}

	private ResponseDTO searchLockStatusForStore(CustomerProfile profile,
			@Valid SearchLockStatusDTO searchLockStatusDto) {
		log.info("searchLockStatusForStore method started!! Data ->> Request : {}, StoreDetail : {}",
				searchLockStatusDto, profile);
		return null;
	}

	private ResponseDTO searchLockStatusForAgent(AgentDetail agent, @Valid SearchLockStatusDTO searchLockStatusDto) {

		log.info("searchLockStatusForAgent method started!! Data ->> Request : {}, AgentDetail : {}",
				searchLockStatusDto, agent);
		return null;
	}

}
