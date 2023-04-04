package com.finnomo.mw.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.MerchantCoreMasterData;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.ResubmitOrgKycDTO;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.KycType;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.SubKYCTypes;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.SubKyc;
import com.finnomo.mw.repo.SubKycRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.ValidatorUtility;
import com.finnomo.mw.util.WebClientUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ResubmitOrgKycRequestService extends BORequest {

	@Autowired
	private SubKycRepository subKycRepository;

	@Autowired
	private WebClientUtility webClient;

	@Override
	public boolean isTicketMandatory() {
		return true;
	}

	@Override
	public void validateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto) {
		ResubmitOrgKycDTO resubmitOrgKycDTO = getDTO(agentActionDto);

		ValidatorUtility.isNotNull(resubmitOrgKycDTO.getNewCRN(), ResponseCodeConstant.INVALID_REQUEST_CODE);
		ValidatorUtility.isNotNull(resubmitOrgKycDTO.getCrnExpiryDate(), ResponseCodeConstant.INVALID_CRN_DATE_CODE);
		ValidatorUtility.isNotNull(resubmitOrgKycDTO.getCrnImageId(), ResponseCodeConstant.INVALID_REQUEST_CODE);

		if (DateUtility.isOlderDate(resubmitOrgKycDTO.getCrnExpiryDate())) {
			log.info("CrnExpiryDate can't be older than today\", ");
			throw new ValidationException(ResponseCodeConstant.INVALID_CRN_DATE_CODE);
		}

		validateCustomerProfile(agentActionDto, UserType.ORGANIZATION);

		CustomerKyc customerKyc = validateCustomerKyc(resubmitOrgKycDTO.getCustomerId());
		if (!KycStatus.REJECTED.equals(customerKyc.getKycStatus())
				&& !KycStatus.FAILURE.equals(customerKyc.getKycStatus())) {
			log.info("Kyc is not rejected yet, So can not proceed with resubmit");
			throw new ValidationException(ResponseCodeConstant.KYC_PENDING_CODE);
		}

		List<SubKyc> subKycs = subKycRepository.findAllByCustomerKycIdAndIsActive(customerKyc.getKycDetailsId(), true);
		ValidatorUtility.isNotNull(subKycs, ResponseCodeConstant.NO_DATA_FOUND_CODE);
		resubmitOrgKycDTO.setSubKycs(subKycs);
		resubmitOrgKycDTO.setOrganizationDetails(validateOrganizationDetails(agentActionDto.getCustomerId()));
	}

	@Override
	public ResponseDTO initiateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto) {
		ResubmitOrgKycDTO resubmitOrgKycDTO = getDTO(agentActionDto);

		CustomerKyc customerKyc = resubmitOrgKycDTO.getCustomerKyc();
		List<SubKyc> subKycs = resubmitOrgKycDTO.getSubKycs();
		customerKyc.setIsEnabled(Boolean.FALSE);
		subKycs.forEach(x -> {
			x.setIsActive(Boolean.FALSE);
			x.setSubKycStatus(KycStatus.FAILURE);
		});
		MerchantCoreMasterData masterData = MerchantCoreMasterData.builder().customerKyc(customerKyc)
				.orgSubKycList(subKycs).build();

		webClient.saveCore(CoreAPIConstants.SAVE_MERCHANT, masterData);

		customerKyc = CustomerKyc.builder().isEnabled(true).customerId(resubmitOrgKycDTO.getCustomerId())
				.kycStatus(KycStatus.PENDING).kycType(KycType.FULL).residentId(resubmitOrgKycDTO.getNewCRN())
				.ridExpiryDate(new Date(resubmitOrgKycDTO.getCrnExpiryDate())).build();

		subKycs = createSubKycData(resubmitOrgKycDTO.getCustomerId());

		masterData.setCustomerKyc(customerKyc);
		masterData.setOrgSubKycList(subKycs);

		masterData = webClient.saveCore(CoreAPIConstants.SAVE_MERCHANT, masterData, MerchantCoreMasterData.class);
		resubmitOrgKycDTO.setCustomerKyc(masterData.getCustomerKyc());
		resubmitOrgKycDTO.setSubKycs(masterData.getOrgSubKycList());

//		TODO: Ticket Task

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private List<SubKyc> createSubKycData(Long customerId) {
		List<SubKyc> subKycList = new ArrayList<>();
		List<SubKYCTypes> orgSubKYCTypeList = new ArrayList<>();

		orgSubKYCTypeList.add(SubKYCTypes.BANK_ACCOUNT);
		orgSubKYCTypeList.add(SubKYCTypes.COMMERCIAL_REGISTRATION);
		orgSubKYCTypeList.add(SubKYCTypes.COMPUTER_CARD);
		orgSubKYCTypeList.add(SubKYCTypes.ORG_ADMIN_DETAILS);
		orgSubKYCTypeList.add(SubKYCTypes.MERCHANT_AGREEMENT_FORM);
		orgSubKYCTypeList.add(SubKYCTypes.SIGNATORY_QID);

		for (SubKYCTypes orgSubKYCTypes : orgSubKYCTypeList) {
			subKycList.add(SubKyc.builder().customerId(String.valueOf(customerId)).isActive(true)
					.subKycStatus(KycStatus.PENDING).subKycType(orgSubKYCTypes).build());
		}
		return subKycList;
	}

	@Override
	public ResponseDTO performAction(HttpServletRequest request, AgentActionDto agentActionDto) {
		ResubmitOrgKycDTO resubmitOrgKycDTO = getDTO(agentActionDto);

		CustomerKyc customerKyc = resubmitOrgKycDTO.getCustomerKyc();
		List<SubKyc> subKycs = resubmitOrgKycDTO.getSubKycs();

		customerKyc.setKycStatus(KycStatus.SUCCESS);
		subKycs.forEach(x -> x.setSubKycStatus(KycStatus.SUCCESS));

		MerchantCoreMasterData masterData = MerchantCoreMasterData.builder().customerKyc(customerKyc)
				.orgSubKycList(subKycs).build();

		webClient.saveCore(CoreAPIConstants.SAVE_MERCHANT, masterData);

		eventLockService.unlockByEvent(resubmitOrgKycDTO.getCustomerId(), LockEventType.KYC_APPROVED);
		eventLockService.unlockByEvent(resubmitOrgKycDTO.getCustomerId(), LockEventType.CR_EXTENDED);

		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private ResubmitOrgKycDTO getDTO(AgentActionDto agentActionDto) {
		return (ResubmitOrgKycDTO) agentActionDto;
	}

}
