package com.finnomo.mw.dto;

import lombok.Data;

@Data
public class DynamicLinkInfo {


	private String domainUriPrefix;
    
	private String link;

	private AndroidPackageInfoRQDTO androidInfo;
	
	private IOSBundleInfoRQDTO iosInfo;
}
