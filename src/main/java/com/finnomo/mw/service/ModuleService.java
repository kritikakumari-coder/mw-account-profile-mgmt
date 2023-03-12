package com.finnomo.mw.service;

import com.finnomo.mw.model.ModuleStepMaster;

public interface ModuleService {

	Boolean isModuleDisabled(String uri);

	ModuleStepMaster findModuleStepByUri(String uri);

}
