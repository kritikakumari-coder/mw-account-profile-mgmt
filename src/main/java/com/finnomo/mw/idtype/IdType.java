package com.finnomo.mw.idtype;

import static com.finnomo.mw.repo.CustomerProfileRepository.RESIDENT_ID;
import static com.finnomo.mw.repo.CustomerProfileRepository.RESIDENT_ID_TYPE;

import java.sql.Date;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;

import com.finnomo.mw.dto.IdDetail;
import com.finnomo.mw.service.EventLockService;

/**
 * @author sagar.kalra
 */

public abstract class IdType {

	@Autowired
	protected EventLockService eventLockService;

	public abstract void validateSignature(IdDetail idDetail);

	public Date getRidExpiryDate(IdDetail idDetail) {
		return new Date(idDetail.getIdExpiry());
	}

	public void getUpdates(Map<String, Object> profileUpdates, IdDetail idDetail) {
		profileUpdates.put(RESIDENT_ID, idDetail.getIdNumber());
		profileUpdates.put(RESIDENT_ID_TYPE, idDetail.getIdType());
	}

	public abstract void unlockEvents(HttpServletRequest request, Long customerId);

}
