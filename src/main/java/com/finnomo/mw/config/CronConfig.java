package com.finnomo.mw.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ConcurrentHashMap;

@Configuration
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CronConfig {

    private static ConcurrentHashMap<String, Boolean> cronInfoFlag = new ConcurrentHashMap<>();

    public static Boolean isCronRunning(String cronName) {
        if(cronInfoFlag.containsKey(cronName))
            return cronInfoFlag.get(cronName);

        return false;
    }

    public static void markCronRunning(String cronName) {
        cronInfoFlag.put(cronName, Boolean.TRUE);
    }

    public static void markCronCompleted(String cronName) {
        cronInfoFlag.put(cronName, Boolean.FALSE);
    }

}
