package com.finnomo.mw.search.service;

import java.lang.reflect.Field;
import java.util.Date;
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
import com.finnomo.mw.dto.SearchMasterDataObject;
import com.finnomo.mw.model.Address;
import com.finnomo.mw.model.Address.AddressTypeEnum;
import com.finnomo.mw.model.CustomerAuth;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerRFIFields;
import com.finnomo.mw.model.WalletData;
import com.finnomo.mw.repo.AddressRepository;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerRFIFieldsRepository;
import com.finnomo.mw.repo.WalletDataRepository;
import com.finnomo.mw.util.MessageService;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SearchUserAdditionalFields implements SearchUserService {

	@Autowired
	private AddressRepository addressRepository;
	@Autowired
	private CustomerAuthRepository customerAuthRepository;
	@Autowired
	private WalletDataRepository walletDataRepository;

	@Autowired
	private CustomerRFIFieldsRepository customerRFIFieldsRepository;
	@Autowired
	private MessageService messageService;
	@Value("${brand.name}")
	private String brandName;

	@Override
	public void search(HttpServletRequest request, CustomerProfile profile, SearchMasterDataObject masterData) {
		try {
			Boolean isRfiRequired = false;
			String rfiMessage = "";
			Boolean isBiometricEnabled = false;
			AdditionalFieldsDTO additionalFieldsDTO = null;
			WalletData walletData;
			Long customerId = profile.getCustomerId();
			CustomerAuth customerAuth = customerAuthRepository.findByCustomerId(customerId);
			walletData = walletDataRepository.findByCustomerId(customerId);
			String walletLimit = walletData.getWalletLimit();
			isBiometricEnabled = customerAuth.getIsBiometricEnabled();
			List<Address> customerAddressLst = addressRepository.findAllByCustomerId(customerId);
			List<CustomerRFIFields> rfiFields = customerRFIFieldsRepository
					.findAllByCustomerIdAndIsActiveAndRfiFieldValueIsNull(customerId, true);
			Date dateOfBirth = profile.getDateOfBirth();
			StringBuilder sb = new StringBuilder();
			for (CustomerRFIFields rfiField : rfiFields) {
				sb.append(rfiField.getRfiFieldName());
				sb.append(", ");
			}
			if (!rfiFields.isEmpty()) {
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

			masterData.setAdditionalFields(additionalFieldsDTO);
		} catch (Exception e) {
			log.error("Exception occured:{}", e);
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

}
