package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.model.ModuleStepMaster;

public interface ModuleStepMasterRepository extends JpaRepository<ModuleStepMaster, Long>{

	ModuleStepMaster findFirstByUriIgnoreCase(String uri);

}
