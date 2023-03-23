package com.finnomo.mw.config;

import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.model.HbLimitModuleWise;
import com.finnomo.mw.repo.HbLimitModuleWiseRepository;

@Component
public class QcbPropertiesLoader {

    private static final Logger log = LoggerFactory.getLogger("QCBLogs");
    
    @Autowired
    private HbLimitModuleWiseRepository hbLimitModuleWiseRepository;
    @Autowired
    private Map<String, Integer> hbLimitMap;

    @PostConstruct
	private void load() {
        log.info("Loading Module wise heartbeat limit..");
        List<HbLimitModuleWise> limits = hbLimitModuleWiseRepository.findAll();
        for (HbLimitModuleWise limit : limits) {          
            if(limit.getModuleName() != null && limit.getHbLimit() != 0) {
                log.info("HeartBeat limit for module {} is {}.", limit.getModuleName(), limit.getHbLimit());
                hbLimitMap.put(limit.getModuleName(), limit.getHbLimit());
            }
        }
	}
}