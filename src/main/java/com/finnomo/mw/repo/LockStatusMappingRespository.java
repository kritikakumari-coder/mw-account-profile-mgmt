package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.LockStatusMapping;
import com.finnomo.mw.model.LockStatusMapping.LockStatusMapType;

@Repository
public interface LockStatusMappingRespository extends JpaRepository<LockStatusMapping, Long>{

	LockStatusMapping findByTypeStatus(LockStatusMapType type1);
	
}
