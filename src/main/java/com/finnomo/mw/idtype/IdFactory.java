package com.finnomo.mw.idtype;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.enums.ResidentIdType;

/**
 * @author sagar.kalra
 */

@Service
public class IdFactory {

	@Autowired
	private QID qid;
	@Autowired
	private Passport passport;
	@Autowired
	private Gccid gccid;

	public IdType getInstance(ResidentIdType residentIdType) {
		IdType idType = null;
		switch (residentIdType) {
		case QID:
			idType = qid;
			break;
		case PASSPORT:
			idType = passport;
			break;
		case GCCID:
			idType = gccid;
			break;
		default:
			break;
		}
		return idType;
	}

}
