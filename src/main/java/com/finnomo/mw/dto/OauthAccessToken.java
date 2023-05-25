package com.finnomo.mw.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OauthAccessToken implements Serializable {

	private static final long serialVersionUID = 8213262289302879517L;

	private Long oauthAccessTokenId;

	private String tokenId;

//	private DefaultOAuth2AccessToken accessToken;

	private String authenticationId;

	private String username;

	private String clientId;

	private String authentication;

	private String deviceID;
	
	private String userDetailId;
	
	private String userSubType;
	
	private String userType;
	
//	private DefaultOAuth2RefreshToken refreshToken;
	
	private Timestamp updateTimestamp;

	public String getAuthentication() {
		return authentication;
	}

//	public void setAuthentication(OAuth2Authentication authentication) {
//		this.authentication = SerializableObjectConverter.serialize(authentication);
//	}

	public void setAuthentication(String authentication) {
		this.authentication = authentication;
	}

}