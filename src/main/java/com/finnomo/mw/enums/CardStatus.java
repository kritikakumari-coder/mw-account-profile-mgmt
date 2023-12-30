/**
 * 
 */
package com.finnomo.mw.enums;

import java.util.Arrays;
import java.util.List;

/**
 * @author shiv1.pandey
 *
 */
public enum CardStatus {

	ACTIVE, INACTIVE, PROCESSING, UNALLOCATED, ALLOCATED, LOCKED, BLOCKED, SURRENDERD, DELINKED, REPLACED, DORMANT,
	PICKUP, EXPIRED_CARD, STOLEN, LOST, RESTRICTED, FRAUD, UNLOCKED;
	
	private static List<CardStatus> activeCardEnums =  Arrays.asList(ACTIVE,PROCESSING,ALLOCATED,PICKUP,INACTIVE);

	public static List<CardStatus> getActiveCardEnums() {
		return activeCardEnums;
	}
	
}
