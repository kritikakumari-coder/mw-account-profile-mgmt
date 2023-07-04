package com.finnomo.mw.repo;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.enums.KycType;
import com.finnomo.mw.enums.UserSubType;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.model.KycLimitEmbeddable;
import com.finnomo.mw.model.KycLimitMaster;

public interface KycLimitMasterRepository extends JpaRepository<KycLimitMaster, Long> {

	Optional<KycLimitMaster> findById(KycLimitEmbeddable id);

	List<KycLimitMaster> findAllByUpdateTimestampGreaterThanEqualAndUpdateTimestampLessThanOrderByUpdateTimestampDesc(
			Timestamp startDate, Timestamp endDate);

	KycLimitMaster findByUserTypeAndUserSubTypeAndKycType(UserType userType, UserSubType userSubType, KycType kycType);
}
