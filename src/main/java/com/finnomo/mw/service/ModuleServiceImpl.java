package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.finnomo.mw.model.ModuleStepMaster;
import com.finnomo.mw.repo.ModuleStepMasterRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ModuleServiceImpl implements ModuleService{
	
	@Autowired
	private ModuleStepMasterRepository moduleStepRepo;
	
	@Override
	public ModuleStepMaster findModuleStepByUri(String uri) {
		return moduleStepRepo.findFirstByUriIgnoreCase(uri);
	}
	
	@Override
	public Boolean isModuleDisabled(String uri) {
		try {
			ModuleStepMaster stepMaster = moduleStepRepo.findFirstByUriIgnoreCase(uri);
			if (stepMaster != null && stepMaster.getModule() != null && Boolean.TRUE.equals(stepMaster.getModule().getIsDisabled())) {
				log.info("Module {} is Disabled", stepMaster.getModule().getModuleName());
				return true;
			} else {
				return false;
			}
		} catch (Exception ex) {
			log.error("Exception while checking isModuleDisabled {}", ex.getMessage());
			return true;
		}
	}

}
