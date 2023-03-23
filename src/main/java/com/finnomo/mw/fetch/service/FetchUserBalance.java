/**
 * 
 */
package com.finnomo.mw.fetch.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.APIConstants;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.LoggerConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.BalanceResponseDTO;
import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.FetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerWallet;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.CustomerWalletRepository;
import com.finnomo.mw.util.Utility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author shiv1.pandey
 *
 */
@Service
@Slf4j
public class FetchUserBalance implements FetchUserService {

	@Autowired
	CustomerProfileRepository userProfileRepo;

	@Autowired
	CustomerWalletRepository userWallet;

	@Override
	public void fetch(HttpServletRequest request, FetchDto fetchDto, FetchMasterDataObject masterData) {

		Long requestId = null;
		try {
			ResponseDTO response = null;
			requestId = Utility.getRequestId(request);
			log.info("RequestId:{} , findFirstOrgByMobile :{} ", requestId, fetchDto.getMobile());
			CustomerProfile orgProfile = userProfileRepo.findFirstByMobileAndUserTypeAndUserSubType(
					fetchDto.getMobile(), fetchDto.getUserType(), fetchDto.getUserSubType());
			response = validateProfile(orgProfile);
			if (response.getStatusCode() != ResponseCodeConstant.SUCCESS_CODE) {
				masterData.setUserBalanceDTO((BalanceResponseDTO) response.getData());
				return;
			}

			if ((!("ALL".equalsIgnoreCase(fetchDto.getNationality()))) && (fetchDto.getNationality() != null
					&& ((ApplicationConstants.NON_QATARI.equalsIgnoreCase(fetchDto.getNationality())
							&& isCustomerQATARI(orgProfile.getCustomerNationality()))
							|| (!ApplicationConstants.NON_QATARI.equalsIgnoreCase(fetchDto.getNationality())
									&& !fetchDto.getNationality()
											.equalsIgnoreCase(orgProfile.getCustomerNationality()))))) {
				log.info(ApplicationConstants.LOG_PREFIX + LoggerConstants.MISMATCH_NATIONALITY_REQUEST_CUSTOMER,
						APIConstants.BALANCE, requestId, null, fetchDto.getNationality(),
						orgProfile.getCustomerNationality());
				masterData.setUserBalanceDTO((BalanceResponseDTO) response.getData());
				return;
			}

			CustomerWallet wallet = userWallet.findByCustomerId(orgProfile.getCustomerId());
			masterData.setUserBalanceDTO(BalanceResponseDTO.builder().balance(wallet.getBalance()).build());
		} catch (Exception e) {
			log.error(ApplicationConstants.LOG_PREFIX + LoggerConstants.FETCH_BALANCE_ENCOUNTERED_ERRORS,
					APIConstants.BALANCE, requestId, null, e.getMessage());
		}

	}

	private ResponseDTO validateProfile(CustomerProfile profile) {
		if (profile != null && profile.getIsEnabled())
			return ResponseDTO.builder().statusCode(ResponseCodeConstant.SUCCESS_CODE).data(profile).build();
		else
			return ResponseDTO.builder().statusCode(ResponseCodeConstant.NO_ACTIVE_CUSTOMER_FOUND_CODE).build();
	}

}
