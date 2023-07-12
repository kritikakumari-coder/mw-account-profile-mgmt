package com.finnomo.mw.util;

import java.util.Collection;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import com.finnomo.mw.exception.ValidationException;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */
@Slf4j
public class ValidatorUtility {

	private ValidatorUtility() {
	}

	private static final String EMAIL_VERIFICATION = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";

	private static final Pattern p = Pattern.compile(EMAIL_VERIFICATION);

	public static boolean isValidMsisdn(String msisdn) {
		if (StringUtils.isBlank(msisdn))
			return false;
		try {
			if (!StringUtils.isNumeric(msisdn) || msisdn.length() != 8) {
				log.info("Mobile number validation failed ");
				return false;

			}

			if (msisdn.startsWith("0")) {
				log.info("Mobile number validation failed :{}", msisdn);
				return false;
			}

		} catch (Exception e) {
			log.error("Error while validating msisdn : {} ", e);
			return false;
		}

		return true;
	}

	public static boolean isValidEmail(String email) {
		if (StringUtils.isBlank(email))
			return false;
		email = email.toLowerCase();
		boolean isValidEmail = false;
		isValidEmail = p.matcher(email).find();
		return isValidEmail;
	}

	public static void isNull(Object object, int statusCode, Object[] args) {
		if (object != null) {
			log.info("object is not null: {}", object);
			throw new ValidationException(statusCode, args);
		}
	}

	public static void isNull(Object object, int statusCode) {
		isNull(object, statusCode, null);
	}

	public static void isNotNull(Object object, int statusCode, Object[] args) {
		if (object == null) {
			log.info("object is null: {}");
			throw new ValidationException(statusCode, args);
		}

		if (object instanceof Collection) {
			@SuppressWarnings("rawtypes")
			Collection<?> collection = (Collection) object;
			if (CollectionUtils.isEmpty(collection)) {
				log.info("collection is Empty: {}");
				throw new ValidationException(statusCode, args);
			}
		}
	}

	public static void isNotNull(Object object, int statusCode) {
		isNotNull(object, statusCode, null);
	}

}
