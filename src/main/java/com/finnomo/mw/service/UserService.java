package com.finnomo.mw.service;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.ModuleName;
import com.finnomo.mw.model.CustomerProfile;

public interface UserService {
	
	ResponseDTO deregisterAtQcb(String api, Long requestId, CustomerProfile profile, ModuleName moduleName);

}
