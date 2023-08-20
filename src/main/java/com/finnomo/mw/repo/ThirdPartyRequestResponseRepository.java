package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.ThirdPartyRequestResponseLogger;


@Repository
public interface ThirdPartyRequestResponseRepository extends JpaRepository<ThirdPartyRequestResponseLogger, Long>{

	
}
