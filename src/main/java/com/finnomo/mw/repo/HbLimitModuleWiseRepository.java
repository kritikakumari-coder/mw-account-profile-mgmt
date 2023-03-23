package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.model.HbLimitModuleWise;

@Repository
public interface HbLimitModuleWiseRepository extends JpaRepository<HbLimitModuleWise, Long>{

}
