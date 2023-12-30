package com.finnomo.mw.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;

@Service
public class MaskUtility {

	private static final Logger log = LoggerFactory.getLogger("API_Log");

	private MaskUtility() {
	}

	public static String getMaskedMobileNumber(String mobileNumber, int maskDigits) {

		int len = mobileNumber.length();
		String result = "";
		try {
			result = mobileNumber.substring(0, len - maskDigits) + getMaskedString(maskDigits);
		} catch (Exception exception) {
			log.info("Exception:{} , while masking mobile number", exception.getMessage());
		}

		return result;
	}

	public static String getMaskedString(int maskDigits) {
		StringBuilder sb = new StringBuilder();

		for (int i = 0; i < maskDigits; i++) {
			sb.append(ApplicationConstants.DEFAULT_MAKSED_BITS);
		}

		return sb.toString();
	}

	public static String maskFullName(String fullName) {

		StringBuilder sb = new StringBuilder();
		String[] names = fullName.split(" ");

		for (int i = 0; i < names.length; i++) {
			sb.append(getMaskedFullName(names[i]));
			sb.append(" ");
		}

		return sb != null ? sb.toString().trim() : "";

	}

	public static String getMaskedFullName(String fullName) {

		int len = fullName.length();
		int midLen = len / 2;
		String result = "";
		try {
			result = fullName.substring(0, len % 2 == 0 ? midLen : midLen + 1) + getMaskedString(midLen);
		} catch (Exception exception) {
			log.info("Exception:{} , while masking full name", exception.getMessage());
		}

		return result;
	}

}
