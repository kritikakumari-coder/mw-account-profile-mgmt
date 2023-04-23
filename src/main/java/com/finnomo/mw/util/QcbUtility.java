package com.finnomo.mw.util;

import java.util.List;

import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.QCBParameter;
import com.finnomo.mw.enums.RequestType;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.enums.ThirdPartyStatus;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.CustomerProfile;
import com.finnomo.mw.model.CustomerProfile.OrganizationWalletType;
import com.finnomo.mw.model.RegulatoryRequestSteps;

@Service
public class QcbUtility {
	private QcbUtility() {
	}

	public static String getQcbCustomerType(CustomerProfile profile) {
		if (profile.getUserType().equals(UserType.ORGANIZATION)) {
			if (profile.getReferenceId().equals("1")) {
				return QCBParameter.CustomerType.TELLER.getValue();
			} else if (profile.getOrgWalletType().equals(OrganizationWalletType.BUSINESS)) {
				return QCBParameter.CustomerType.BUSINESS.getValue();
			} else {
				return QCBParameter.CustomerType.MERCHANT.getValue();
			}
		} else if (profile.getUserType().equals(UserType.STORE)) {
			return QCBParameter.CustomerType.MERCHANT.getValue();
		} else if (profile.getResidentIdType().equals(ResidentIdType.PASSPORT)
				|| profile.getResidentIdType().equals(ResidentIdType.PP)
		/* || profile.getResidentIdType().equals(ResidentIdType.GCCID) */) {
			return QCBParameter.CustomerType.VISNONGCC.getValue();
		} else if (profile.getResidentIdType().equals(ResidentIdType.GCCID)) {
			return QCBParameter.CustomerType.VISGCC.getValue();
		}

		return QCBParameter.CustomerType.PERSON.getValue();
	}

	public static String getQcbAccountType(CustomerProfile profile) {
		if (profile.getUserType().equals(UserType.ORGANIZATION) || profile.getUserType().equals(UserType.STORE)) {
			return QCBParameter.AccountType.SERVICE_NUMBER.getValue();
		}
		return QCBParameter.AccountType.MOBILE_NUMBER.getValue();
	}

	public static String getQcbAccountServiceNumber(CustomerProfile profile, String qcbMsisdnPrefix) {
		if (profile.getUserType().equals(UserType.ORGANIZATION) || profile.getUserType().equals(UserType.STORE)) {
			return profile.getServiceNumber();
		}
		return qcbMsisdnPrefix + profile.getMobile();
	}

	public static String getIdentificationType(CustomerProfile profile) {
		if (profile.getUserType().equals(UserType.ORGANIZATION) || profile.getUserType().equals(UserType.STORE)) {
			return QCBParameter.IdentificationType.COMMERCIAL_REGISTRATION_NUMBER.getValue();
		} else if (profile.getResidentIdType() != null) {
			if (profile.getResidentIdType().equals(ResidentIdType.QID)
					|| profile.getResidentIdType().equals(ResidentIdType.QatarID)) {
				return QCBParameter.IdentificationType.QID.getValue();
			} else if (profile.getResidentIdType().equals(ResidentIdType.PASSPORT)
					|| profile.getResidentIdType().equals(ResidentIdType.PP)) {
				return QCBParameter.IdentificationType.PASSPORT.getValue();
			} else if (profile.getResidentIdType().equals(ResidentIdType.GCCID)) {
				return QCBParameter.IdentificationType.GCCID.getValue();
			}

		}
		return QCBParameter.IdentificationType.QID.getValue();
	}

	public static String getQcbCustomerId(CustomerProfile profile) {
		if (profile.getUserType().equals(UserType.ORGANIZATION) || profile.getUserType().equals(UserType.STORE)) {
			return profile.getCommercialRegistrationNumber();
		} else if (profile.getResidentIdType() != null) {
			if (profile.getResidentIdType().equals(ResidentIdType.QID)
					|| profile.getResidentIdType().equals(ResidentIdType.QatarID)
					|| profile.getResidentIdType().equals(ResidentIdType.GCCID)) {
				return profile.getResidentId();
			} else if (profile.getResidentIdType().equals(ResidentIdType.PASSPORT)
					|| profile.getResidentIdType().equals(ResidentIdType.PP)) {
				return profile.getResidentId() + "-" + profile.getQatarVisaNumber();
			}
		}
		return profile.getMobile();
	}

	public static String getQcbCustomerAccountRegcode(Long qcbCustomerAccountRegcode,
			String qcbCustomerAccountRegcodePrefix) {

		if (qcbCustomerAccountRegcode < 1000) {
			String tmp = String.valueOf(1000 + qcbCustomerAccountRegcode);
			return qcbCustomerAccountRegcodePrefix + tmp.substring(1);
		}

		return null;
	}

	public static String getQcbIdIssuingCountryCode(CustomerProfile profile, String defaultQcbCountryCode,
			String nationalityCountryCode) {
		if (profile.getResidentIdType() == null) {
			return defaultQcbCountryCode;
		} else if (profile.getResidentIdType().equals(ResidentIdType.QID)
				|| profile.getResidentIdType().equals(ResidentIdType.QatarID)) {
			return defaultQcbCountryCode;
		} else if (profile.getResidentIdType().equals(ResidentIdType.PASSPORT)
				|| profile.getResidentIdType().equals(ResidentIdType.PP)
				|| profile.getResidentIdType().equals(ResidentIdType.GCCID)) {
			return nationalityCountryCode;
		}
		return defaultQcbCountryCode;
	}

	public static Boolean isRecordOpen(List<RegulatoryRequestSteps> qcbRequestSteps) {
		Boolean r = false;
		for (RegulatoryRequestSteps qcbRequestStep : qcbRequestSteps) {
			if (qcbRequestStep.getStatus().equals(ThirdPartyStatus.SUCCESS)
					&& qcbRequestStep.getRequestType().equals(RequestType.RECORD_OPENING)) {
				r = true;
				break;
			}
		}
		return r;
	}

	public static Boolean isAccountOpen(List<RegulatoryRequestSteps> qcbRequestSteps) {
		Boolean r = false;
		for (RegulatoryRequestSteps qcbRequestStep : qcbRequestSteps) {
			if (qcbRequestStep.getStatus().equals(ThirdPartyStatus.SUCCESS)
					&& qcbRequestStep.getRequestType().equals(RequestType.ACCOUNT_OPENING)) {
				r = true;
				break;
			}
		}
		return r;
	}

	public static Boolean isRecordClosed(List<RegulatoryRequestSteps> qcbRequestSteps) {
		Boolean r = false;
		for (RegulatoryRequestSteps qcbRequestStep : qcbRequestSteps) {
			if (qcbRequestStep.getStatus().equals(ThirdPartyStatus.SUCCESS)
					&& qcbRequestStep.getRequestType().equals(RequestType.RECORD_CLOSING)) {
				r = true;
				break;
			}
		}
		return r;
	}

	public static Boolean isAccountClosed(List<RegulatoryRequestSteps> qcbRequestSteps) {
		Boolean r = false;
		for (RegulatoryRequestSteps qcbRequestStep : qcbRequestSteps) {
			if (qcbRequestStep.getStatus().equals(ThirdPartyStatus.SUCCESS)
					&& qcbRequestStep.getRequestType().equals(RequestType.ACCOUNT_CLOSING)) {
				r = true;
				break;
			}
		}
		return r;
	}

}
