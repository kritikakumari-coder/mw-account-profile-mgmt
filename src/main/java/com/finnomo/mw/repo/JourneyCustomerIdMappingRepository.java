package com.finnomo.mw.repo;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.finnomo.mw.model.JourneyCustomerIdMapping;
import com.finnomo.mw.model.JourneyCustomerIdMapping.JourneyStatus;

public interface JourneyCustomerIdMappingRepository extends JpaRepository<JourneyCustomerIdMapping, Long> {

	default JourneyCustomerIdMapping findByActiveJourneyCode(String journeyCode) {
		return findByJourneyCodeAndStatus(journeyCode, JourneyStatus.ACTIVE);
	}
	
	JourneyCustomerIdMapping findByJourneyCode(String journeyCode);

	@Modifying
	@Transactional
	@Query("UPDATE JourneyCustomerIdMapping j SET j.status = 'INACTIVE' WHERE j.journeyCode = :journeyCode")
	Integer deactivateByJourneyCode(String journeyCode);

	JourneyCustomerIdMapping findByJourneyCodeAndStatus(String journeyCode, JourneyStatus status);

}
