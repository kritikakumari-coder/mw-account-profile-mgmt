package com.finnomo.mw.idtype;

import static com.finnomo.mw.repo.CustomerProfileRepository.PASSPORT_EXPIRY_DATE;
import static com.finnomo.mw.repo.CustomerProfileRepository.QATAR_VISA_NUMBER;

import java.sql.Date;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.IdDetail;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.exception.ValidationException;
import com.finnomo.mw.util.DateUtility;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class Passport extends IdType {

	@Override
	public void validateSignature(IdDetail idDetail) {
		String rid = idDetail.getIdNumber();
		if (!StringUtils.isAlphanumeric(rid) || rid.length() > 50) {
			log.info("Invalid RID: {}", rid);
			throw new ValidationException(ResponseCodeConstant.INVALID_RID_CODE,
					new Object[] { ResidentIdType.PASSPORT, rid });
		}

		if (idDetail.getVisaNumber() == null || idDetail.getVisaExpiry() == null) {
			log.info("Visa Details are mandatory");
			throw new ValidationException(ResponseCodeConstant.REGISTRATION_EXCEPTION,
					new Object[] { "'Visa Details not provided'" });
		}
	}

	@Override
	public Date getRidExpiryDate(IdDetail idDetail) {
		Long requestExpiry = idDetail.getIdExpiry();
		if (idDetail.getVisaExpiry() > idDetail.getIdExpiry())
			requestExpiry = idDetail.getVisaExpiry();

		Long passPortExpiry = DateUtility.getTimeStampFromDayCount(ApplicationConstants.PASSPORT_EXPIRY_DAY_COUNT)
				.getTime();
		if (requestExpiry == null || passPortExpiry < requestExpiry)
			return new Date(passPortExpiry);

		return new Date(requestExpiry);
	}

	@Override
	public void getUpdates(Map<String, Object> profileUpdates, IdDetail idDetail) {
		super.getUpdates(profileUpdates, idDetail);
		profileUpdates.put(PASSPORT_EXPIRY_DATE, idDetail.getIdExpiry());
		profileUpdates.put(QATAR_VISA_NUMBER, idDetail.getVisaNumber());
	}

	@Override
	public void unlockEvents(HttpServletRequest request, Long customerId) {
		eventLockService.unlockByEvent(request, customerId, LockEventType.PASSPORT_EXTENDED, null, null);
	}

}
