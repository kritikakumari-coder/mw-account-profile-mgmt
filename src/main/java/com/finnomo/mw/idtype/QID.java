package com.finnomo.mw.idtype;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.finnomo.mw.constants.ResponseCodeConstant;
import com.finnomo.mw.dto.IdDetail;
import com.finnomo.mw.enums.LockEventType;
import com.finnomo.mw.enums.ResidentIdType;
import com.finnomo.mw.exception.ValidationException;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sagar.kalra
 */

@Service
@Slf4j
public class QID extends IdType {

	@Override
	public void validateSignature(IdDetail idDetail) {
		String rid= idDetail.getIdNumber();
		if (!StringUtils.isNumeric(rid) || rid.length() != 11) {
			log.info("Invalid RID: {}", rid);
			throw new ValidationException(ResponseCodeConstant.INVALID_RID_CODE,
					new Object[] { ResidentIdType.QID, rid });
		}
	}

	@Override
	public void unlockEvents(HttpServletRequest request, Long customerId) {
		eventLockService.unlockByEvent(request, customerId, LockEventType.QID_EXTENDED, null, null);
		eventLockService.unlockByEvent(request, customerId, LockEventType.QID_EXTENDED_LE_30, null, null);
	}

}
