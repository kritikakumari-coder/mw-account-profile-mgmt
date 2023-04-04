package com.finnomo.mw.service;

import static com.finnomo.mw.repo.CustomerKycRepository.KYC_STATUS;
import static com.finnomo.mw.repo.CustomerKycRepository.RESIDENT_ID;
import static com.finnomo.mw.repo.CustomerKycRepository.RID_EXPIRY_DATE;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.AgentActionDto;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.UpdateOrgKycExpiryDTO;
import com.finnomo.mw.enums.DocumentType;
import com.finnomo.mw.enums.KycStatus;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.model.CustomerKyc;
import com.finnomo.mw.model.OrganizationDetails;
import com.finnomo.mw.repo.OrganizationDetailsRepository;
import com.finnomo.mw.util.DateUtility;
import com.finnomo.mw.util.ValidatorUtility;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UpdateOrgKycExpiryRequestService extends BORequest {

	@Override
	public boolean isTicketMandatory() {
		return true;
	}

	@Override
	public void validateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto) {
		UpdateOrgKycExpiryDTO updateKycExpiryDTO = getDTO(agentActionDto);
		ValidatorUtility.isNotNull(updateKycExpiryDTO.getDocumentNumber(),
				ResponseCodeConstant.SOAP_ERR_DOCUMENT_INVALID_CODE);
		ValidatorUtility.isNotNull(updateKycExpiryDTO.getDocumentType(),
				ResponseCodeConstant.SOAP_ERR_DOCUMENT_INVALID_CODE);
		ValidatorUtility.isNotNull(updateKycExpiryDTO.getDocumentExpiryDate(),
				ResponseCodeConstant.INVALID_CRN_DATE_CODE);
		ValidatorUtility.isNotNull(updateKycExpiryDTO.getDocumentImageId(), ResponseCodeConstant.INVALID_REQUEST_CODE);

		if (DateUtility.isOlderDate(updateKycExpiryDTO.getDocumentExpiryDate())) {
			log.info("DocumentExpiryDate can't be older than today\", ");
			throw new ValidationException(ResponseCodeConstant.INVALID_CRN_DATE_CODE);
		}

		OrganizationDetails organizationDetails = validateOrganizationDetails(updateKycExpiryDTO.getCustomerId());

		if (DocumentType.CR.equals(updateKycExpiryDTO.getDocumentType())
				&& !updateKycExpiryDTO.getDocumentNumber().equals(organizationDetails.getCrNo())) {
			log.info(" CR number mismatch, profile CR no :{}", organizationDetails.getCrNo());
			throw new ValidationException(ResponseCodeConstant.SOAP_ERR_DOCUMENT_INVALID_CODE);
		}

		CustomerKyc customerKyc = validateCustomerKyc(updateKycExpiryDTO.getCustomerId());
		if (KycStatus.FAILURE.equals(customerKyc.getKycStatus())
				|| KycStatus.REJECTED.equals(customerKyc.getKycStatus())) {
			log.info("Kyc is already rejected ");
			throw new ValidationException(ResponseCodeConstant.FAILURE_CODE);
		}

		validateCustomerProfile(updateKycExpiryDTO, UserType.ORGANIZATION);
		updateKycExpiryDTO.setOrgDetails(organizationDetails);
	}

	@Override
	public ResponseDTO initiateBoRequest(HttpServletRequest request, AgentActionDto agentActionDto) {
		return null;
	}

	@Override
	public ResponseDTO performAction(HttpServletRequest request, AgentActionDto agentActionDto) {
		UpdateOrgKycExpiryDTO updateKycExpiryDTO = getDTO(agentActionDto);
		CustomerKyc customerKyc = updateKycExpiryDTO.getCustomerKyc();
		Map<String, Object> kycUpdates = new HashMap<>();
		kycUpdates.put(KYC_STATUS, KycStatus.SUCCESS);
		kycUpdates.put(RESIDENT_ID, updateKycExpiryDTO.getDocumentNumber());
		kycUpdates.put(RID_EXPIRY_DATE, new Date(updateKycExpiryDTO.getDocumentExpiryDate()));

		OrganizationDetails organizationDetails = updateKycExpiryDTO.getOrgDetails();
		Map<String, Object> orgDetailsUpdates = new HashMap<>();
		orgDetailsUpdates.put(OrganizationDetailsRepository.CR_NO, updateKycExpiryDTO.getDocumentNumber());
		orgDetailsUpdates.put(OrganizationDetailsRepository.CR_EXPIRY,
				DateUtility.getDateFromLong(updateKycExpiryDTO.getDocumentExpiryDate(), DateUtility.DD_MM_YYYY));

		customerKycRepository.update(customerKyc, kycUpdates);
		organizationDetailsRepository.update(organizationDetails, orgDetailsUpdates);

		eventLockService.unlockByEvent(updateKycExpiryDTO.getCustomerId(), LockEventType.CR_EXTENDED);
		return responseDTOBuilder.build(ResponseCodeConstant.SUCCESS_CODE);
	}

	private UpdateOrgKycExpiryDTO getDTO(AgentActionDto agentActionDto) {
		return (UpdateOrgKycExpiryDTO) agentActionDto;
	}

}
