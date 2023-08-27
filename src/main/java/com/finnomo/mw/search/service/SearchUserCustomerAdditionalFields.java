package com.finnomo.mw.search.service;

import java.lang.reflect.Field;
import java.sql.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AdditionalFieldsDTO;
import com.finnomo.mw.dto.CustomerProfileCompletionDTO;
import com.finnomo.mw.dto.CustomerSearchMasterDataObject;
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.model.UserDetail;
import com.finnomo.mw.model.WalletData;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerKycRepository;
import com.finnomo.mw.repo.CustomerRFIFieldsRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.repo.WalletDataRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.MessageService;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SearchUserCustomerAdditionalFields implements SearchUserService {

	@Autowired
	private AddressRepository addressRepository;
	@Autowired
	private CustomerAuthRepository customerAuthRepository;
	@Autowired
	private WalletDataRepository walletDataRepository;

	@Autowired
	CustomerKycRepository customerKycRepository;
	@Autowired
	private UserDetailRepository userDetailRepository;

	@Autowired
	private CustomerRFIFieldsRepository customerRFIFieldsRepository;
	@Autowired
	private MessageService messageService;
	@Value("${brand.name}")
	private String brandName;

	@Value("${gccid.kyc.grace.period}")
	private Integer gccidGracePeriod;

	@Value("${qid.kyc.grace.period}")
	private Integer qidGracePeriod;

	@Value("${passport.kyc.grace.period}")
	private Integer passportGracePeriod;
	
	@Value("${app.uri.ios}")
	private String appUriIos;
	@Value("${app.uri.android}")
	private String appUriAndroid;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		try {

			Boolean isRfiRequired = false;
			String rfiMessage = "";
			Boolean isBiometricEnabled = false;
			AdditionalFieldsDTO additionalFieldsDTO = null;
			WalletData walletData;
			Long customerId = profile.getCustomerId();
			UserDetail userDetailData = userDetailRepository.findFirstByCustomerId(customerId);
			CustomerAuth customerAuth = null;
			if(userDetailData != null) {
				customerAuth = customerAuthRepository.findByUserDetailId(userDetailData.getUserDetailId());
			}
			walletData = walletDataRepository.findByCustomerId(0l);
			String walletLimit = walletData != null ? walletData.getWalletLimit() : null;
			isBiometricEnabled = customerAuth != null ? customerAuth.getIsBiometricEnabled() : Boolean.FALSE;
			List<Address> customerAddressLst = addressRepository.findAllByCustomerId(customerId);
			List<CustomerRFIFields> rfiFields = customerRFIFieldsRepository
					.findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(customerId, true);
			Date dateOfBirth = profile.getDateOfBirth();
			StringBuilder sb = new StringBuilder();
			if (!CollectionUtils.isEmpty(rfiFields)) {
				for (CustomerRFIFields rfiField : rfiFields) {
					sb.append(rfiField.getRfiFieldName());
					sb.append(", ");
				}

				isRfiRequired = true;
				rfiMessage = messageService.getMessage(
						String.valueOf(ResponseCodeConstant.RFI_MESSAGE), new Object[] { profile.getResidentId(),
								profile.getMobile(), sb.substring(0, sb.length() - 2), brandName },
						Utility.getLocale(Utility.getRequestLang(request)));

			}

			additionalFieldsDTO = AdditionalFieldsDTO.builder().isBiometricEnabled(isBiometricEnabled)
					.isRfiRequired(isRfiRequired)
					.profileCompletionIndex(getProfileCompletionDetails(request, APIConstants.ADDITIONAL_FIELDS,
							profile, customerAddressLst))
					.walletLimit(walletLimit).rfiRequiredMessage(rfiMessage).dateOfBirth(dateOfBirth).build();

			setExpiryStatus(profile, additionalFieldsDTO);
			setKycRejectionParams(request,profile, additionalFieldsDTO);
			CustomerSearchMasterDataObject customerSearchMasterDataObject = SearchMasterDataObject
					.getCustomerMasterDataObject(masterData);

			customerSearchMasterDataObject.setAdditionalFields(additionalFieldsDTO);
		} catch (Exception e) {
			log.error("Exception occured:{}", e);
		}
	}

	private void setExpiryStatus(CustomerProfile profile, AdditionalFieldsDTO additionalFieldsDTO) {
		Long customerId = profile.getCustomerId();
		Integer gracePeriod = getGracePeriod(profile.getResidentIdType());
		CustomerKyc customerKyc = customerKycRepository
				.findFirstByCustomerIdAndIsEnabledOrderByCreationDateTimeDesc(customerId, true);
		if (customerKyc == null)
			return;
		Object[] args = { profile.getResidentIdType() };
		if (profile.getResidentIdType().equals(ResidentIdType.PASSPORT)) {
			if (profile.getQatarVisaExpiryDate() == null || profile.getPassPortExpiryDate() == null)
				return;
			additionalFieldsDTO.setIdExpiry(profile.getPassPortExpiryDate());
			Long daysCount = DateUtility.getidExpiringDays(profile.getPassPortExpiryDate());

			if (daysCount >= gracePeriod) {
				additionalFieldsDTO.setRidExpiryStatus(0);
				additionalFieldsDTO.setExpiryStatusMessage(messageService.getMessage(ResponseCodeConstant.KYC_STATUS,
						new Object[] { customerKyc.getKycStatus() }));
			} else if (daysCount > 0) {
				additionalFieldsDTO.setRidExpiryStatus(1);
				additionalFieldsDTO.setExpiryStatusMessage(
						messageService.getMessage(ResponseCodeConstant.ID_IS_ABOUT_EXPIRE, args));

			} else {
				additionalFieldsDTO.setRidExpiryStatus(2);
				additionalFieldsDTO
						.setExpiryStatusMessage(messageService.getMessage(ResponseCodeConstant.ID_IS_EXPIRED, args));
			}
			if (DateUtility.getidExpiringDays(profile.getQatarVisaExpiryDate()) < 0) {
				additionalFieldsDTO.setVisaExpiryStatus(2);
				Object[] visa = { "VISA" };
				if (additionalFieldsDTO.getRidExpiryStatus() != 2)
					additionalFieldsDTO.setExpiryStatusMessage(
							messageService.getMessage(ResponseCodeConstant.ID_IS_EXPIRED, visa));
			} else {
				additionalFieldsDTO.setVisaExpiryStatus(0);
			}

		} else {
			if (customerKyc.getRidExpiryDate() == null)
				return;
			additionalFieldsDTO.setIdExpiry(customerKyc.getRidExpiryDate());
			Long daysCount = DateUtility.getidExpiringDays(customerKyc.getRidExpiryDate());
			if (daysCount >= gracePeriod) {
				additionalFieldsDTO.setRidExpiryStatus(0);
				additionalFieldsDTO.setExpiryStatusMessage(messageService.getMessage(ResponseCodeConstant.KYC_STATUS,
						new Object[] { customerKyc.getKycStatus() }));
			} else if (daysCount > 0) {
				additionalFieldsDTO.setRidExpiryStatus(1);
				additionalFieldsDTO.setExpiryStatusMessage(
						messageService.getMessage(ResponseCodeConstant.ID_IS_ABOUT_EXPIRE, args));

			} else {
				additionalFieldsDTO.setRidExpiryStatus(2);
				additionalFieldsDTO
						.setExpiryStatusMessage(messageService.getMessage(ResponseCodeConstant.ID_IS_EXPIRED, args));
			}
		}

	}

	private Integer getGracePeriod(ResidentIdType residentIdType) {
		switch (residentIdType) {
		case QID:
			return qidGracePeriod;
		case PASSPORT:
			return passportGracePeriod;
		case GCCID:
			return gccidGracePeriod;
		default:
			return 0;
		}

	}

	private Integer getProfileCompletionDetails(HttpServletRequest request, String api, CustomerProfile profile,
			List<Address> customerAddressLst) {
		Long requestId = Utility.getRequestId(request);
		try {
			log.info(ApplicationConstants.LOG_PREFIX + " GetProfileCompletionDetails started", api, requestId,
					profile.getCustomerId());

			CustomerProfileCompletionDTO customerProfileCompletionDTO = CustomerProfileCompletionDTO.builder().build();
			BeanUtils.copyProperties(profile, customerProfileCompletionDTO);
			if (!CollectionUtils.isEmpty(customerAddressLst)) {
				for (Address customerAddress : customerAddressLst) {
					if (AddressTypeEnum.PRIMARY.equals(customerAddress.getAddressType())) {
						customerProfileCompletionDTO.setPermanentAddress(true);
					} else if (AddressTypeEnum.SECONDARY.equals(customerAddress.getAddressType())) {
						customerProfileCompletionDTO.setCurrentAddress(true);
					}
				}
			}
			log.info(
					ApplicationConstants.LOG_PREFIX
							+ " GetProfileCompletionDetails >>> customerProfileCompletionDTO : {}",
					api, requestId, profile.getCustomerId(), customerProfileCompletionDTO);
			Integer totalRequiredFields = 0;
			Integer totalRequiredNotNullFields = 0;
			Integer completionPercentage = 0;
			for (Field field : customerProfileCompletionDTO.getClass().getDeclaredFields()) {
				totalRequiredFields++;
				field.setAccessible(true);
				if (field.get(customerProfileCompletionDTO) != null)
					totalRequiredNotNullFields++;
			}
			if (totalRequiredFields != 0)
				completionPercentage = totalRequiredNotNullFields * 100 / totalRequiredFields;
			log.info(ApplicationConstants.LOG_PREFIX
					+ " GetProfileCompletionDetails >>> totalFields : {}, totalNotNullFields : {}, completionPercentage : {}",
					api, requestId, profile.getCustomerId(), totalRequiredFields, totalRequiredNotNullFields,
					completionPercentage);

			return completionPercentage;
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + " GetProfileCompletionDetails errors: {}", api, requestId,
					profile.getCustomerId(), e.getMessage());
			return null;
		}
	}

	private void setKycRejectionParams(HttpServletRequest request, CustomerProfile profile, AdditionalFieldsDTO additionalFieldsDTO) {

		log.info("inside setKycRejectionParams with profile : {} and additionalFieldsDTO : {}",profile,additionalFieldsDTO);
		int failureCounter = 0;
		List<CustomerKyc> customerKycList = customerKycRepository
				.findAllByCustomerIdOrderByCreationDateTimeDesc(profile.getCustomerId());
		CustomerKyc kyc1;

		kyc1 = customerKycList.get(0);
		if (kyc1.getKycStatus().equals((KycStatus.FAILURE))) {
			log.info("First kyc is FAILURE");
			for (CustomerKyc customerKyc : customerKycList) {
				// Consecutive 3 failure condition
				if ((failureCounter < 3 && customerKyc.getKycStatus().equals(KycStatus.SUCCESS))
						|| (failureCounter == 3))
					break;
				else if (failureCounter < 3 && customerKyc.getKycStatus().equals(KycStatus.FAILURE))
					++failureCounter;
			}
			log.info("failure counter: {}",failureCounter);
			String deviceType = request.getHeader(ApplicationConstants.DEVICE_TYPE);
			Object[] args = null;
			if ("ios".equalsIgnoreCase(deviceType)) {
				args = new Object[] { appUriIos,profile.getResidentIdType()};
			} else {
				args = new Object[] { appUriAndroid,profile.getResidentIdType()};
			}
			if (failureCounter < 3) {
				additionalFieldsDTO.setCanKYCbeResubmittedViaApp(true);

				additionalFieldsDTO.setKycRejectionMessage(
						messageService.getMessage((ResponseCodeConstant.REJECTED_KYC_CAN_BE_RESUBMITTED_VIA_APP),args));
			} else {
//				// Three time failure
				additionalFieldsDTO.setCanKYCbeResubmittedViaApp(false);

				additionalFieldsDTO.setKycRejectionMessage(
						messageService.getMessage((ResponseCodeConstant.REJECTED_KYC_CANNOT_BE_RESUBMITTED_VIA_APP),args));
			}
		}

	}

}
