package com.finnomo.mw.dto;

import java.io.Serializable;

import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.enums.Channel;
import com.finnomo.mw.enums.ModuleName;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QcbRequestDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8142723447069439338L;

	private Long requestId;

	private Long customerId;

	private Channel channel;

	private ModuleName moduleName;

	ActionType thirdPartyAction;

}
