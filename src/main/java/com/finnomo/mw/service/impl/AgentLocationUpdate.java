package com.finnomo.mw.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.dto.LocationUpdateDTO;
import com.finnomo.mw.repo.AgentDetailRepository;
import com.finnomo.mw.service.UserBasedLocationUpdateService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AgentLocationUpdate implements UserBasedLocationUpdateService {

	@Autowired
	private AgentDetailRepository agentDetailRepository;

	@Async
	@Override
	public void updateLocation(LocationUpdateDTO locationDTO) {
		String id = locationDTO.getDeviceId();
		String lastLongitude = locationDTO.getLastLongitude();
		String lastLatitude = locationDTO.getLastLatitude();
		String ip = locationDTO.getIp();
		log.info("updating Agent location for agent id :{} with last longitude :{} and last latitude :{}", id,
				lastLongitude, lastLatitude);
		Map<String, Object> updateMap = new HashMap<>();
		updateMap.put(ApplicationConstants.DEVICE_ID, id);
		updateMap.put(ApplicationConstants.LAST_LONGITUDE, lastLongitude);
		updateMap.put(ApplicationConstants.LAST_LATITUDE, lastLatitude);
		updateMap.put(ApplicationConstants.DEVICE_IP, ip);
		agentDetailRepository.updateAgentProfile(locationDTO.getId(), updateMap);
		log.info("Terminal Details Saved Successfully");
	}

}
