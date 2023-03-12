package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.finnomo.mw.enums.ClickAction;
import com.finnomo.mw.model.NotificationEngagementMaster;
import com.finnomo.mw.model.NotificationEngagementMaster.CommunicationMode;
import com.finnomo.mw.model.NotificationEngagementMaster.Platform;

public interface NotificationEngagementMasterRepository extends JpaRepository<NotificationEngagementMaster,Long> {
	NotificationEngagementMaster findFirstByCodeAndCommunicationModeAndPlatformAndIsActive(Integer engagementCode,
			CommunicationMode communicationMode,Platform platform, Boolean isActive);
	
	NotificationEngagementMaster findFirstByClickAction(ClickAction clickAction);
	@Query(value = "SELECT * FROM mw_notification_engagement_master where click_action=:clickAction AND communication_mode=:communicationMode AND platform=:platform AND is_active= 1 AND rownum=1", nativeQuery = true)
	NotificationEngagementMaster findRecordByClickActionAndCommunicationModeAndPlatformAndIsActive(String clickAction, String communicationMode, String platform);
	
}
